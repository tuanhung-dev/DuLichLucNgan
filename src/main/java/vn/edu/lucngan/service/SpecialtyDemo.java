package vn.edu.lucngan.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.dao.OptimisticLockingFailureException;
import vn.edu.lucngan.dto.ManagedSpecialty;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.entity.PublicationStatus;

public final class SpecialtyDemo {
    private static final ConcurrentHashMap<Integer, ManagedSpecialty> STORE = new ConcurrentHashMap<>();
    private static final AtomicInteger NEXT_ID = new AtomicInteger(100);

    static {
        reset();
    }

    private SpecialtyDemo() {}

    public static synchronized void reset() {
        STORE.clear();
        int id = 1;
        for (Specialty item : SpecialtyReadings.previewProducts()) {
            STORE.put(id, new ManagedSpecialty(
                    id,
                    item,
                    PublicationStatus.PUBLISHED,
                    id * 10,
                    1,
                    LocalDateTime.now()
            ));
            id++;
        }
    }

    public static List<ManagedSpecialty> allManaged() {
        return STORE.values().stream()
                .sorted(Comparator.comparingInt(ManagedSpecialty::sortOrder).thenComparingInt(ManagedSpecialty::id))
                .toList();
    }

    public static Optional<ManagedSpecialty> find(int id) {
        return Optional.ofNullable(STORE.get(id));
    }

    public static Optional<ManagedSpecialty> findBySlug(String slug) {
        return STORE.values().stream()
                .filter(record -> record.item().slug().equalsIgnoreCase(slug))
                .findFirst();
    }

    public static List<Specialty> published() {
        return STORE.values().stream()
                .filter(record -> record.status() == PublicationStatus.PUBLISHED)
                .sorted(Comparator.comparingInt(ManagedSpecialty::sortOrder).thenComparingInt(ManagedSpecialty::id))
                .map(ManagedSpecialty::item)
                .toList();
    }

    public static int insert(Specialty item, int sortOrder) {
        int id = NEXT_ID.incrementAndGet();
        var managed = new ManagedSpecialty(
                id,
                item,
                PublicationStatus.DRAFT,
                sortOrder,
                1,
                LocalDateTime.now()
        );
        STORE.put(id, managed);
        return id;
    }

    public static boolean update(int id, int revision, Specialty updated, int sortOrder) {
        var current = STORE.get(id);
        if (current == null) {
            return false;
        }
        if (current.revision() != revision) {
            throw new OptimisticLockingFailureException("Đặc sản vừa được cập nhật. Hãy xem bản mới nhất trước khi sửa lại.");
        }
        var next = new ManagedSpecialty(
                id,
                updated,
                current.status(),
                sortOrder,
                current.revision() + 1,
                LocalDateTime.now()
        );
        STORE.put(id, next);
        return true;
    }

    public static boolean changeStatus(int id, int revision, PublicationStatus target) {
        var current = STORE.get(id);
        if (current == null) {
            return false;
        }
        if (current.revision() != revision) {
            throw new OptimisticLockingFailureException("Đặc sản vừa được cập nhật. Hãy xem bản mới nhất trước khi sửa lại.");
        }
        var next = new ManagedSpecialty(
                id,
                current.item(),
                target,
                current.sortOrder(),
                current.revision() + 1,
                LocalDateTime.now()
        );
        STORE.put(id, next);
        return true;
    }
}
