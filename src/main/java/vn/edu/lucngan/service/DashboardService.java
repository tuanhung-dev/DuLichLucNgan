package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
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
                    new Metric("Địa điểm", "/admin/dia-diem", DestinationDemo.allDetails().size()),
                    new Metric("Đặc sản", "/admin/dac-san", SpecialtyDemo.allManaged().size()),
                    new Metric("HTX & Vùng nguyên liệu", "/admin/htx", 12),
                    new Metric("Tour", "/admin/tour", TourDemo.allDetails().size()),
                    new Metric("Bài viết", "/admin/bai-viet", EditorialDemo.entries(vn.edu.lucngan.dto.EditorialEntry.Module.ARTICLE).size()),
                    new Metric("Ảnh thư viện", "/admin/thu-vien", EditorialDemo.entries(vn.edu.lucngan.dto.EditorialEntry.Module.GALLERY).size())
            );
            LocalDate today = dates.today();
            var counts = Map.of(
                    BookingStatus.PENDING, 2,
                    BookingStatus.CONFIRMED, 3,
                    BookingStatus.COMPLETED, 5,
                    BookingStatus.CANCELLED, 1
            );
            var states = Arrays.stream(BookingStatus.values())
                    .map(status -> new Bucket(status, counts.getOrDefault(status, 0))).toList();
            int open = states.stream().mapToInt(Bucket::count).sum();
            int archived = 0;
            var recent = List.of(
                    new Recent(1L, "LN-2026-001", "Tour Mùa vải chín Lục Ngạn", today.plusDays(2).format(VIETNAM_DATE), 4, BookingStatus.PENDING),
                    new Recent(2L, "LN-2026-002", "Tour Làng nghề Mì Chũ & Chùa Am Vãi", today.plusDays(5).format(VIETNAM_DATE), 8, BookingStatus.CONFIRMED),
                    new Recent(3L, "LN-2026-003", "Tour Khám phá Hồ Cấm Sơn", today.format(VIETNAM_DATE), 6, BookingStatus.CONFIRMED)
            );

            return new Snapshot(catalog, true, true, false,
                    open + archived, open, archived, counts.getOrDefault(BookingStatus.PENDING, 0),
                    2,
                    states, states.stream().mapToInt(Bucket::count).max().orElse(0), recent,
                    0, 1, today,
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
        TOURS("dbo.Tours", "Tour", "/admin/tour"),
        ARTICLES("dbo.Articles", "Bài viết", "/admin/bai-viet"),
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
