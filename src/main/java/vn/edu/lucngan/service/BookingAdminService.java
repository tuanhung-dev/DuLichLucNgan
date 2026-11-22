package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.Booking;
import vn.edu.lucngan.dto.BookingFilter;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.repository.BookingRepository;

@Service
public class BookingAdminService {
    private final BookingRepository bookings;
    private final AdminAccountRepository accounts;
    private final BookingService requests;

    public BookingAdminService(BookingRepository bookings, AdminAccountRepository accounts, BookingService requests) {
        this.bookings = bookings;
        this.accounts = accounts;
        this.requests = requests;
    }

    public boolean available() {
        return bookings.available();
    }

    public LocalDate today() {
        return requests.today();
    }

    public void requireActiveAdmin(String email) {
        requireAdmin(email);
    }

    public CatalogPage<Booking> search(String query, BookingStatus status, LocalDate from, LocalDate to,
                                       boolean archived, int page) {
        var digits = query.matches("[+0-9(). -]+") ? query.replaceAll("[^0-9]", "") : "";
        return bookings.search(new BookingFilter(SpecialtyCatalog.normalize(query), digits, status, from, to, archived), page, 12);
    }

    @Transactional(readOnly = true)
    public Optional<Detail> detail(long id) {
        var today = today();
        return bookings.find(id).map(booking -> {
            var link = bookings.targetLink(booking);
            var actions = booking.nextStatuses(today);
            String confirmationIssue = null;
            if (actions.contains(BookingStatus.CONFIRMED)) {
                try {
                    requests.requireAvailableTarget(booking, link);
                } catch (BookingService.InvalidBooking invalid) {
                    actions = actions.stream().filter(action -> action != BookingStatus.CONFIRMED).toList();
                    confirmationIssue = invalid.getMessage();
                }
            }
            return new Detail(booking, link.orElse(null), bookings.history(id), actions, today, confirmationIssue);
        });
    }

    @Transactional
    public void transition(long id, int revision, BookingStatus target, String email, String note) {
        long actor = requireAdmin(email);
        var prior = current(id, revision);
        if (!prior.nextStatuses().contains(target)) {
            throw new IllegalArgumentException("Trạng thái hiện tại không cho phép thao tác này.");
        }
        if (!prior.nextStatuses(today()).contains(target)) {
            throw new IllegalArgumentException(target == BookingStatus.CONFIRMED
                    ? "Ngày tham quan đã qua. Hãy hủy yêu cầu này."
                    : "Chỉ đánh dấu hoàn thành từ ngày tham quan.");
        }
        String comment = comment(note);
        if (target == BookingStatus.CONFIRMED) {
            requests.requireAvailableTarget(prior, bookings.targetLink(prior));
        }
        if (bookings.transition(prior, target, actor) != 1) {
            throw conflict();
        }
        bookings.log(id, Booking.EventType.STATUS_CHANGED, prior.status(), actor, actorEmail(email), comment);
    }

    @Transactional
    public void archive(long id, int revision, String email, String note) {
        long actor = requireAdmin(email);
        var prior = current(id, revision);
        if (!prior.canArchive()) {
            throw new IllegalArgumentException("Chỉ lưu trữ yêu cầu đã hoàn thành hoặc đã hủy.");
        }
        String comment = comment(note);
        if (bookings.archive(prior, actor) != 1) {
            throw conflict();
        }
        bookings.log(id, Booking.EventType.ARCHIVED, prior.status(), actor, actorEmail(email), comment);
    }

    private Booking current(long id, int revision) {
        var booking = bookings.lock(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu."));
        if (booking.revision() != revision) {
            throw conflict();
        }
        return booking;
    }

    private long requireAdmin(String email) {
        return accounts.activeAdminId(email).orElseThrow(() -> new AccessDeniedException("Quyền quản trị đã thay đổi."));
    }

    private static String actorEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static String comment(String note) {
        var value = note == null ? "" : note.strip();
        if (value.length() > 400) {
            throw new IllegalArgumentException("Ghi chú xử lý tối đa 400 ký tự.");
        }
        return value.isEmpty() ? null : value;
    }

    private static OptimisticLockingFailureException conflict() {
        return new OptimisticLockingFailureException("Yêu cầu đã được cập nhật. Hãy xem trạng thái mới rồi thao tác lại.");
    }

    public record Detail(Booking booking, Booking.Link target, List<Booking.Event> history,
                         List<BookingStatus> actions, LocalDate today, String confirmationIssue) {}
}
