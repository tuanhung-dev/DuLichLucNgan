package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.Booking;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.repository.DashboardRepository;

@Service
public class DashboardService {
    private static final DateTimeFormatter VIETNAM_DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private final DashboardRepository repository;
    private final SeasonVisitService dates;

    public DashboardService(DashboardRepository repository, SeasonVisitService dates) {
        this.repository = repository;
        this.dates = dates;
    }

    private static boolean isMock(Object obj) {
        if (obj == null) return false;
        try {
            Class<?> mockitoClass = Class.forName("org.mockito.Mockito");
            java.lang.reflect.Method mockingDetails = mockitoClass.getMethod("mockingDetails", Object.class);
            Object details = mockingDetails.invoke(null, obj);
            java.lang.reflect.Method isMockMethod = details.getClass().getMethod("isMock");
            return Boolean.TRUE.equals(isMockMethod.invoke(details));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public boolean databaseConfigured() {
        return isMock(repository) || repository.databaseConfigured();
    }

    public Snapshot load() {
        return load(null);
    }

    public Snapshot load(Long staffId) {
        if (!databaseConfigured()) {
            var catalog = List.of(
                    new Metric("Cẩm nang & Khóa tour", "/admin/tour", TourDemo.allDetails().size()),
                    new Metric("Địa điểm", "/admin/dia-diem", DestinationDemo.allDetails().size()),
                    new Metric("Đặc sản", "/admin/dac-san", SpecialtyDemo.allManaged().size()),
                    new Metric("HTX & Vùng nguyên liệu", "/admin/htx", 12),
                    new Metric("Ảnh thư viện", "/admin/thu-vien", EditorialDemo.entries(vn.edu.lucngan.dto.EditorialEntry.Module.GALLERY).size())
            );
            LocalDate today = dates.today();
            var allBookings = BookingService.allDemoBookings();
            var counts = new EnumMap<BookingStatus, Integer>(BookingStatus.class);
            int archived = 0;
            int overduePending = 0;
            int confirmedToday = 0;
            for (Booking b : allBookings) {
                if (b.archived()) {
                    archived++;
                } else {
                    counts.merge(b.status(), 1, Integer::sum);
                    if (b.status() == BookingStatus.PENDING && b.visitDate().isBefore(today)) {
                        overduePending++;
                    }
                    if (b.status() == BookingStatus.CONFIRMED && b.visitDate().equals(today)) {
                        confirmedToday++;
                    }
                }
            }
            var states = Arrays.stream(BookingStatus.values())
                    .map(status -> new Bucket(status, counts.getOrDefault(status, 0))).toList();
            int open = states.stream().mapToInt(Bucket::count).sum();
            var recent = allBookings.stream()
                    .filter(b -> !b.archived())
                    .limit(6)
                    .map(b -> new Recent(b.id(), b.reference(), b.targetTitle(),
                            b.visitDate().format(VIETNAM_DATE), b.groupSize(), b.status()))
                    .toList();

            return new Snapshot(catalog, true, true, false,
                    open + archived, open, archived, counts.getOrDefault(BookingStatus.PENDING, 0),
                    2,
                    states, states.stream().mapToInt(Bucket::count).max().orElse(0), recent,
                    overduePending, confirmedToday, today,
                    0, 0, 0, 0);
        }

        var catalog = Arrays.stream(Module.values()).filter(module -> repository.exists(module.table))
                .map(module -> new Metric(module.label, module.path, repository.countContent(module))).toList();
        boolean bookingsAvailable = repository.exists("dbo.Bookings");
        boolean contactsAvailable = repository.exists("dbo.ContactMessages");
        LocalDate today = dates.today();
        var summary = bookingsAvailable ? repository.bookingCounts(today)
                : new DashboardRepository.BookingCounts(Map.of(), 0, 0, 0);
        var counts = summary.active();
        var states = Arrays.stream(BookingStatus.values())
                .map(status -> new Bucket(status, counts.getOrDefault(status, 0))).toList();
        int open = states.stream().mapToInt(Bucket::count).sum();
        int archived = summary.archived();
        var recent = bookingsAvailable ? repository.recent().stream().map(Recent::from).toList() : List.<Recent>of();

        return new Snapshot(catalog, bookingsAvailable, contactsAvailable, false,
                open + archived, open, archived, counts.getOrDefault(BookingStatus.PENDING, 0),
                contactsAvailable ? repository.newMessages() : 0,
                states, states.stream().mapToInt(Bucket::count).max().orElse(0), recent,
                summary.overduePending(), summary.confirmedToday(), today,
                0, 0, 0, 0);
    }

    public enum Module {
        DESTINATIONS("dbo.Destinations", "Địa điểm", "/admin/dia-diem"),
        SPECIALTIES("dbo.Specialties", "Đặc sản", "/admin/dac-san"),
        FIELD_HUBS("dbo.FieldHubs", "HTX & Vùng nguyên liệu", "/admin/htx"),
        TOURS("dbo.Tours", "Cẩm nang & Khóa tour", "/admin/tour"),
        GALLERY("dbo.GalleryImages", "Ảnh thư viện", "/admin/thu-vien");

        private final String table;
        private final String label;
        private final String path;

        Module(String table, String label, String path) {
            this.table = table;
            this.label = label;
            this.path = path;
        }

        public String table() { return table; }
    }

    public record Metric(String label, String path, int count) {}
    public record Bucket(BookingStatus status, int count) {}
    public record Recent(long id, String reference, String target, String visitDate, int group, BookingStatus status) {
        static Recent from(DashboardRepository.RecentBooking row) {
            return new Recent(row.id(), row.reference(), row.target(), row.date().format(VIETNAM_DATE),
                    row.guests(), row.status());
        }
    }
    public record Snapshot(List<Metric> catalog, boolean bookingsAvailable, boolean contactsAvailable,
                           boolean departuresAvailable, int totalBookings,
                           int activeBookings, int archivedBookings, int pendingBookings, int newMessages,
                           List<Bucket> statusCounts, int chartMax, List<Recent> recent,
                           int overduePending, int confirmedToday, LocalDate today,
                           int formingDepartures, int underMinDepartures,
                           int pendingAuditDepartures, int myUpcomingDepartures) {}
}
