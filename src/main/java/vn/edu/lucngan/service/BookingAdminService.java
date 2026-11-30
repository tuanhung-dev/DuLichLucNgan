package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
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
    private final TourCatalog tours;

    public BookingAdminService(BookingRepository bookings,
                               AdminAccountRepository accounts,
                               BookingService requests,
                               TourCatalog tours) {
        this.bookings = bookings;
        this.accounts = accounts;
        this.requests = requests;
        this.tours = tours;
    }

    public boolean available() {
        return bookings.available();
    }

    public LocalDate today() {
        return requests.today();
    }

    public AdminAccountRepository.StaffIdentity requireActiveStaff(String email) {
        return accounts.activeStaff(email)
                .or(() -> accounts.activeAdminId(email)
                        .map(id -> new AdminAccountRepository.StaffIdentity(
                                id, email, "Quản trị viên", vn.edu.lucngan.dto.ManagedAccount.Role.ADMIN, null, true, null)))
                .orElseThrow(() -> new AccessDeniedException("Quyền quản trị đã thay đổi."));
    }

    public CatalogPage<Booking> search(String query, BookingStatus status, LocalDate from, LocalDate to,
                                       boolean archived, int page) {
        if (!bookings.available()) {
            String normalized = SpecialtyCatalog.normalize(query);
            var filtered = BookingService.allDemoBookings().stream()
                    .filter(b -> b.archived() == archived)
                    .filter(b -> status == null || b.status() == status)
                    .filter(b -> from == null || !b.visitDate().isBefore(from))
                    .filter(b -> to == null || !b.visitDate().isAfter(to))
                    .filter(b -> normalized.isEmpty() || SpecialtyCatalog.normalize(
                            b.fullName() + " " + b.reference() + " " + b.phone() + " " + b.targetTitle()).contains(normalized))
                    .toList();
            return CatalogPage.from(filtered, page, 12);
        }
        var digits = query.matches("[+0-9(). -]+") ? query.replaceAll("[^0-9]", "") : "";
        return bookings.search(new BookingFilter(SpecialtyCatalog.normalize(query), digits, status, from, to, archived),
                page, 12);
    }

    public Optional<Booking.Detail> detail(long id) {
        if (!bookings.available()) {
            return BookingService.findDemoBooking(id).map(record -> {
                Booking b = record.booking();
                LocalDate today = today();
                String targetPath = resolveTargetPath(b);
                var actions = buildActions(b, today);
                return new Booking.Detail(b, targetPath, List.copyOf(record.history()), actions, today, null);
            });
        }
        return bookings.find(id).map(booking -> {
            LocalDate today = today();
            var link = bookings.targetLink(booking);
            var path = link.filter(Booking.Link::published)
                    .map(item -> (booking.tourId() != null ? "/tour/" : "/dia-diem/") + item.slug())
                    .orElse(null);
            String issue = null;
            if (!booking.archived() && booking.nextStatuses().contains(BookingStatus.CONFIRMED)) {
                try {
                    requests.requireAvailableTarget(booking, link);
                } catch (IllegalArgumentException exception) {
                    issue = exception.getMessage();
                }
            }
            return new Booking.Detail(booking, path, bookings.history(id), buildActions(booking, today), today, issue);
        });
    }

    @Transactional
    public void transition(long id, int revision, BookingStatus target, String note, String actorEmail) {
        var staff = requireActiveStaff(actorEmail);
        var cleanNote = clean(note);
        if (!bookings.available()) {
            var record = BookingService.findDemoBooking(id)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn."));
            Booking current = record.booking();
            if (current.revision() != revision) {
                throw new OptimisticLockingFailureException("Đơn vừa thay đổi.");
            }
            if (!current.nextStatuses().contains(target)) {
                throw new IllegalArgumentException("Không thể chuyển sang trạng thái này.");
            }
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            Booking next = new Booking(
                    current.id(), current.reference(), current.fullName(), current.phone(), current.email(),
                    current.visitDate(), current.groupSize(), current.note(), current.tourId(), current.destinationId(),
                    current.targetTitle(), target, current.revision() + 1,
                    current.createdAt(), now, current.archivedAt(), current.sessionSlot(),
                    current.unitPrice(), current.totalPrice());
            BookingService.updateDemoBooking(id, next, new Booking.Event(
                    Booking.EventType.STATUS_CHANGED, current.status(), target, staff.email(), cleanNote, now));
            return;
        }
        var current = bookings.lock(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn."));
        if (current.archived()) {
            throw new IllegalArgumentException("Yêu cầu đã được lưu trữ.");
        }
        if (current.revision() != revision) {
            throw new OptimisticLockingFailureException("Đơn vừa thay đổi.");
        }
        if (!current.nextStatuses(today()).contains(target)) {
            throw new IllegalArgumentException("Không thể chuyển trạng thái lúc này.");
        }
        if (bookings.transition(current, target, staff.id()) != 1) {
            throw new OptimisticLockingFailureException("Đơn vừa thay đổi.");
        }
        bookings.log(id, Booking.EventType.STATUS_CHANGED, current.status(), staff.id(), staff.email(), cleanNote);
    }

    @Transactional
    public void archive(long id, int revision, String note, String actorEmail) {
        var staff = requireActiveStaff(actorEmail);
        var cleanNote = clean(note);
        if (!bookings.available()) {
            var record = BookingService.findDemoBooking(id)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn."));
            Booking current = record.booking();
            if (current.revision() != revision || !current.canArchive()) {
                throw new IllegalArgumentException("Chỉ lưu trữ được đơn đã hoàn thành hoặc đã hủy.");
            }
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            Booking archived = new Booking(
                    current.id(), current.reference(), current.fullName(), current.phone(), current.email(),
                    current.visitDate(), current.groupSize(), current.note(), current.tourId(), current.destinationId(),
                    current.targetTitle(), current.status(), current.revision() + 1,
                    current.createdAt(), now, now, current.sessionSlot(),
                    current.unitPrice(), current.totalPrice());
            BookingService.updateDemoBooking(id, archived, new Booking.Event(
                    Booking.EventType.ARCHIVED, current.status(), current.status(), staff.email(), cleanNote, now));
            return;
        }
        var current = bookings.lock(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn."));
        if (current.archived() || !current.canArchive() || current.revision() != revision) {
            throw new IllegalArgumentException("Chỉ lưu trữ được đơn đã hoàn thành hoặc đã hủy.");
        }
        if (bookings.archive(current, staff.id()) != 1) {
            throw new OptimisticLockingFailureException("Đơn vừa thay đổi.");
        }
        bookings.log(id, Booking.EventType.ARCHIVED, current.status(), staff.id(), staff.email(), cleanNote);
    }

    private String resolveTargetPath(Booking b) {
        if (b.tourId() != null) {
            return tours.publishedTours().stream()
                    .filter(t -> t.id() == b.tourId())
                    .map(t -> "/tour/" + t.slug())
                    .findFirst().orElse(null);
        }
        return null;
    }

    private List<Booking.Action> buildActions(Booking booking, LocalDate today) {
        if (booking.archived()) {
            return List.of();
        }
        List<BookingStatus> allowed = bookings.available()
                ? booking.nextStatuses(today)
                : booking.nextStatuses();
        return allowed.stream().map(target -> switch (target) {
            case CONFIRMED -> new Booking.Action(target, "Duyệt đơn đặt tour",
                    "Xác nhận tiếp nhận lịch đặt tour của khách.", true);
            case COMPLETED -> new Booking.Action(target, "Đánh dấu hoàn thành",
                    "Chuyến đi đã hoàn thành.", true);
            case CANCELLED -> new Booking.Action(target, "Hủy đơn",
                    "Hủy đơn đặt tour này.", false);
            case PENDING -> throw new IllegalStateException();
        }).toList();
    }

    private static String clean(String value) {
        if (value == null) {
            return null;
        }
        var trimmed = value.strip();
        return trimmed.isEmpty() ? null : trimmed.length() <= 400 ? trimmed : trimmed.substring(0, 400);
    }
}
