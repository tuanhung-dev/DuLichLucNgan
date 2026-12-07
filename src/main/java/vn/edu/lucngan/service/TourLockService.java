package vn.edu.lucngan.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.TourLockState;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.repository.TourLockRepository;

@Service
public class TourLockService {
    private static final AtomicReference<TourLockState.GlobalLock> IN_MEMORY_GLOBAL =
            new AtomicReference<>(TourLockState.GlobalLock.unlocked());
    private static final Map<Integer, TourLockState.TourLock> IN_MEMORY_TOUR_LOCKS = new ConcurrentHashMap<>();

    static {
        resetDemoLocks();
    }

    private final TourLockRepository repository;
    private final AdminAccountRepository accounts;

    public TourLockService(TourLockRepository repository, AdminAccountRepository accounts) {
        this.repository = repository;
        this.accounts = accounts;
    }

    public static void resetDemoLocks() {
        IN_MEMORY_GLOBAL.set(TourLockState.GlobalLock.unlocked());
        IN_MEMORY_TOUR_LOCKS.clear();
        for (var d : TourDemo.allDetails()) {
            int id = d.tour().id();
            IN_MEMORY_TOUR_LOCKS.put(id, new TourLockState.TourLock(
                    id, d.tour().slug(), d.tour().content().title(), false, null, null));
        }
    }

    public static void syncInMemoryTour(int id, String slug, String title) {
        IN_MEMORY_TOUR_LOCKS.compute(id, (k, existing) -> existing == null
                ? new TourLockState.TourLock(id, slug, title, false, null, null)
                : new TourLockState.TourLock(id, slug, title, existing.locked(), existing.reason(), existing.lockedAt()));
    }

    public static void removeInMemoryTour(int id) {
        IN_MEMORY_TOUR_LOCKS.remove(id);
    }

    public boolean available() {
        return repository.available();
    }

    public TourLockState.GlobalLock globalLock() {
        if (!repository.settingsAvailable()) {
            return IN_MEMORY_GLOBAL.get();
        }
        return repository.loadGlobalLock();
    }

    public Optional<TourLockState.TourLock> tourLock(int tourId) {
        if (!repository.tourLockColumnsAvailable()) {
            syncFromDemoStore();
            return Optional.ofNullable(IN_MEMORY_TOUR_LOCKS.get(tourId));
        }
        return repository.findTourLock(tourId);
    }

    public Map<Integer, TourLockState.TourLock> activeTourLocksByTourId() {
        Map<Integer, TourLockState.TourLock> active = new HashMap<>();
        for (var lock : allManagedTourLocks()) {
            if (lock.locked()) {
                active.put(lock.tourId(), lock);
            }
        }
        return active;
    }

    public List<TourLockState.TourLock> allManagedTourLocks() {
        if (!repository.tourLockColumnsAvailable()) {
            syncFromDemoStore();
            return IN_MEMORY_TOUR_LOCKS.values().stream()
                    .sorted(Comparator.comparingInt(TourLockState.TourLock::tourId))
                    .toList();
        }
        return repository.listAllTourLocks();
    }

    private static void syncFromDemoStore() {
        for (var d : TourDemo.allDetails()) {
            syncInMemoryTour(d.tour().id(), d.tour().slug(), d.tour().content().title());
        }
    }

    public TourLockState.LockDecision checkTourDisplayLock(int tourId) {
        var global = globalLock();
        if (global.locked()) {
            return new TourLockState.LockDecision(true, "GLOBAL", global.effectiveReason());
        }
        var tourLock = tourLock(tourId).orElse(null);
        if (tourLock != null && tourLock.locked()) {
            return new TourLockState.LockDecision(true, "TOUR", tourLock.displayReason());
        }
        return TourLockState.LockDecision.open();
    }

    public TourLockState.LockDecision checkBookingAllowed(Integer tourId) {
        var global = globalLock();
        if (global.locked()) {
            return new TourLockState.LockDecision(true, "GLOBAL", global.effectiveReason());
        }
        if (tourId != null) {
            var tourLock = tourLock(tourId).orElse(null);
            if (tourLock != null && tourLock.locked()) {
                return new TourLockState.LockDecision(true, "TOUR", tourLock.displayReason());
            }
        }
        return TourLockState.LockDecision.open();
    }

    @Transactional
    public void updateGlobalSettings(boolean globalLocked, String reason, String adminEmail) {
        long adminId = requireAdminId(adminEmail);
        String cleanReason = clean(reason, 500);
        if (globalLocked && cleanReason == null) {
            cleanReason = TourLockState.DEFAULT_GLOBAL_REASON;
        }
        String storedReason = cleanReason == null ? TourLockState.DEFAULT_GLOBAL_REASON : cleanReason;
        if (!repository.settingsAvailable()) {
            IN_MEMORY_GLOBAL.set(new TourLockState.GlobalLock(globalLocked, storedReason, LocalDateTime.now()));
            return;
        }
        repository.saveGlobalSettings(globalLocked, storedReason, adminId);
    }

    @Transactional
    public void updateTourLock(int tourId, boolean locked, String reason, String adminEmail) {
        long adminId = requireAdminId(adminEmail);
        String cleanReason = clean(reason, 400);
        if (locked && cleanReason == null) {
            cleanReason = TourLockState.DEFAULT_TOUR_REASON;
        }
        if (!repository.tourLockColumnsAvailable()) {
            syncFromDemoStore();
            var existing = IN_MEMORY_TOUR_LOCKS.get(tourId);
            String title = existing != null ? existing.title() : ("Tour #" + tourId);
            String slug = existing != null ? existing.slug() : ("tour-" + tourId);
            IN_MEMORY_TOUR_LOCKS.put(tourId, new TourLockState.TourLock(
                    tourId, slug, title, locked, cleanReason, locked ? LocalDateTime.now() : null));
            return;
        }
        repository.findTourLock(tourId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tour cần cập nhật khóa."));
        repository.updateTourLock(tourId, locked, cleanReason, adminId);
    }

    private long requireAdminId(String email) {
        return accounts.activeAdminId(normalizeEmail(email))
                .orElseThrow(() -> new AccessDeniedException("Chỉ Admin điều hành mới có quyền cấu hình khóa tour."));
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    private static String clean(String value, int maxLen) {
        if (value == null) {
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() <= maxLen ? trimmed : trimmed.substring(0, maxLen);
    }
}
