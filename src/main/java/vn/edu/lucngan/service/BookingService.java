package vn.edu.lucngan.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.Booking;
import vn.edu.lucngan.dto.BookingForm;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.entity.SessionSlot;
import vn.edu.lucngan.repository.BookingRepository;

@Service
public class BookingService {
    private static final Map<Long, DemoBookingRecord> DEMO_BOOKINGS = new ConcurrentHashMap<>();
    private static final Map<String, Long> DEMO_BY_REF = new ConcurrentHashMap<>();
    private static final Map<String, Long> DEMO_BY_TOKEN = new ConcurrentHashMap<>();
    private static final AtomicLong DEMO_SEQ = new AtomicLong(100);

    record DemoBookingRecord(Booking booking, Long customerUserId, List<Booking.Event> history) {}

    private final BookingRepository bookings;
    private final TourCatalog tours;
    private final DestinationCatalog destinations;
    private final SeasonVisitService seasons;
    private final TourAvailability availability;
    private final ObjectProvider<TourLockService> locksProvider;

    public BookingService(BookingRepository bookings, TourCatalog tours, DestinationCatalog destinations,
                          SeasonVisitService seasons, TourAvailability availability) {
        this(bookings, tours, destinations, seasons, availability, null);
    }

    @Autowired
    public BookingService(BookingRepository bookings, TourCatalog tours, DestinationCatalog destinations,
                          SeasonVisitService seasons, TourAvailability availability,
                          ObjectProvider<TourLockService> locksProvider) {
        this.bookings = bookings;
        this.tours = tours;
        this.destinations = destinations;
        this.seasons = seasons;
        this.availability = availability;
        this.locksProvider = locksProvider;
    }

    static {
        seedDemoBookings();
    }

    public static void resetDemoBookings() {
        DEMO_BOOKINGS.clear();
        DEMO_BY_REF.clear();
        DEMO_BY_TOKEN.clear();
        DEMO_SEQ.set(100);
        seedDemoBookings();
    }

    private static void seedDemoBookings() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDate today = LocalDate.now();

        Booking booking1 = new Booking(
                1L,
                "LN-B92F4A70E31C8D2140A1",
                "Khách hàng mẫu",
                "0912345678",
                "khachhang@lucngan.vn",
                today.plusDays(7),
                4,
                "Gia đình 4 người (2 người lớn, 2 trẻ em). Nhờ chuẩn bị nước uống và HDV giới thiệu cách chăm sóc vải.",
                1,
                null,
                "Một buổi ghé vườn vải",
                BookingStatus.CONFIRMED,
                1,
                now.minusDays(2),
                now.minusDays(1),
                null,
                SessionSlot.MORNING,
                BigDecimal.valueOf(180_000),
                BigDecimal.valueOf(720_000)
        );

        Booking booking2 = new Booking(
                2L,
                "LN-71C0A5F92D8B3410E592",
                "Khách hàng mẫu",
                "0912345678",
                "khachhang@lucngan.vn",
                today.minusDays(14),
                2,
                "Chuyến đi rất ý nghĩa, cảnh chùa Am Vãi rất thanh tịnh và bưởi ngọt thơm.",
                3,
                null,
                "Hành trình cam bưởi & Chùa cổ Am Vãi",
                BookingStatus.COMPLETED,
                2,
                now.minusDays(20),
                now.minusDays(13),
                null,
                SessionSlot.MORNING,
                BigDecimal.valueOf(280_000),
                BigDecimal.valueOf(560_000)
        );

        DEMO_BOOKINGS.put(1L, new DemoBookingRecord(booking1, null, new CopyOnWriteArrayList<>(List.of(
                new Booking.Event(Booking.EventType.RECEIVED, null, BookingStatus.PENDING, "khachhang@lucngan.vn", "Đặt tour qua website", now.minusDays(2)),
                new Booking.Event(Booking.EventType.STATUS_CHANGED, BookingStatus.PENDING, BookingStatus.CONFIRMED, "admin@lucngan.vn", "Đã duyệt và xác nhận chỗ cho đoàn.", now.minusDays(1))
        ))));
        DEMO_BY_REF.put("LN-B92F4A70E31C8D2140A1", 1L);

        DEMO_BOOKINGS.put(2L, new DemoBookingRecord(booking2, null, new CopyOnWriteArrayList<>(List.of(
                new Booking.Event(Booking.EventType.RECEIVED, null, BookingStatus.PENDING, "khachhang@lucngan.vn", "Đặt tour qua website", now.minusDays(20)),
                new Booking.Event(Booking.EventType.STATUS_CHANGED, BookingStatus.PENDING, BookingStatus.CONFIRMED, "admin@lucngan.vn", "Đã xác nhận đoàn", now.minusDays(19)),
                new Booking.Event(Booking.EventType.STATUS_CHANGED, BookingStatus.CONFIRMED, BookingStatus.COMPLETED, "admin@lucngan.vn", "Chuyến đi hoàn thành tốt đẹp", now.minusDays(13))
        ))));
        DEMO_BY_REF.put("LN-71C0A5F92D8B3410E592", 2L);
    }

    public static void linkDemoBookingsToCustomer(String email, long customerUserId) {
        if (email == null || email.isBlank()) {
            return;
        }
        String clean = email.strip().toLowerCase(Locale.ROOT);
        for (var entry : DEMO_BOOKINGS.entrySet()) {
            var record = entry.getValue();
            if (record != null && record.booking().email() != null
                    && record.booking().email().strip().equalsIgnoreCase(clean)) {
                DEMO_BOOKINGS.put(entry.getKey(), new DemoBookingRecord(record.booking(), customerUserId, record.history()));
            }
        }
    }

    public static List<Booking> allDemoBookings() {
        return DEMO_BOOKINGS.values().stream()
                .map(DemoBookingRecord::booking)
                .sorted((a, b) -> Long.compare(b.id(), a.id()))
                .toList();
    }

    public List<Booking> bookingsForTour(int tourId) {
        if (!available()) {
            return allDemoBookings().stream()
                    .filter(b -> !b.archived() && Objects.equals(b.tourId(), tourId))
                    .toList();
        }
        return bookings.search(new vn.edu.lucngan.dto.BookingFilter("", "", null, null, null, false), 1, 200)
                .items().stream()
                .filter(b -> Objects.equals(b.tourId(), tourId))
                .toList();
    }

    static Optional<DemoBookingRecord> findDemoBooking(long id) {
        return Optional.ofNullable(DEMO_BOOKINGS.get(id));
    }

    static void updateDemoBooking(long id, Booking updated, Booking.Event event) {
        var current = DEMO_BOOKINGS.get(id);
        if (current != null) {
            if (event != null) {
                current.history().add(event);
            }
            DEMO_BOOKINGS.put(id, new DemoBookingRecord(updated, current.customerUserId(), current.history()));
        }
    }

    public boolean available() {
        return bookings.available();
    }

    public LocalDate today() {
        return seasons.today();
    }

    public Booking.Choices choices() {
        var publishedTours = tours.publishedTours();
        Optional<SeasonSchedule> season = publishedTours.stream().anyMatch(tour -> tour.content().lycheeOnly())
                ? seasons.publishedSchedule() : Optional.empty();
        var tourChoices = publishedTours.stream()
                .filter(tour -> availability.statusWithLock(tour, season).planningAvailable())
                .map(tour -> new Booking.Choice("tour:" + tour.slug(),
                        tour.content().title() + " · " + tour.content().groupLabel(),
                        tour.content().minGroup(), tour.content().price(), tour.content().priceUnit()))
                .toList();
        var placeChoices = destinations.references().stream()
                .map(place -> new Booking.Choice("dia-diem:" + place.slug(), place.title(), 1)).toList();
        return new Booking.Choices(tourChoices, placeChoices);
    }

    public Optional<Booking.Selection> selection(String target) {
        if (target == null || !target.matches("(?:tour|dia-diem):[a-z0-9]+(?:-[a-z0-9]+)*")) {
            return Optional.empty();
        }
        String slug = target.substring(target.indexOf(':') + 1);
        if (target.startsWith("tour:")) {
            return tours.detail(slug).map(detail -> {
                var info = detail.tour().content();
                String dates = info.lycheeOnly()
                        ? seasons.publishedSchedule().map(SeasonSchedule::displayDates).orElse(null)
                        : null;
                String meta = info.durationLabel() + " · " + info.groupLabel()
                        + (info.lycheeOnly() ? " · Theo mùa vải" : " · Quanh năm");
                return new Booking.Selection("Tour đã chọn", info.title(), "/tour/" + detail.tour().slug(),
                        meta, dates, info.minGroup(), info.maxGroup(), info.price(), info.priceUnit());
            });
        }
        return destinations.detail(slug).map(detail -> {
            var info = detail.place().content();
            var profile = info.effectiveProfile();
            String meta = info.category().label() + " · " + info.area()
                    + (profile.hasText(profile.bestSeason()) ? " · " + profile.bestSeason() : "");
            return new Booking.Selection("Địa điểm đã chọn", info.title(), "/dia-diem/" + detail.place().slug(),
                    meta, null, 1, null);
        });
    }

    @Transactional
    public String submit(BookingForm form) {
        return submit(form, null);
    }

    @Transactional
    public String submit(BookingForm form, Long customerUserId) {
        UUID token = bookingToken(form.token());
        if (!available()) {
            Long existingId = DEMO_BY_TOKEN.get(token.toString());
            if (existingId != null && DEMO_BOOKINGS.containsKey(existingId)) {
                return DEMO_BOOKINGS.get(existingId).booking().reference();
            }
            return storeDemo(form, token, customerUserId);
        }
        return bookings.referenceForUpdate(token).orElseGet(() -> storeDb(form, token, customerUserId));
    }

    private ValidatedInput validateBookingInput(BookingForm form) {
        var locks = locksProvider == null ? null : locksProvider.getIfAvailable();
        if (locks != null && locks.globalLock().locked()) {
            throw invalid("target", locks.globalLock().effectiveReason());
        }
        LocalDate date;
        try {
            date = LocalDate.parse(form.visitDate());
        } catch (DateTimeParseException exception) {
            throw invalid("visitDate", "Chọn ngày tham quan hợp lệ.");
        }
        if (date.getYear() < 1 || date.getYear() > 9999 || date.isBefore(seasons.today())) {
            throw invalid("visitDate", "Chọn ngày tham quan từ hôm nay trở đi.");
        }
        if (form.groupSize() == null || form.groupSize() < 1 || form.groupSize() > 50) {
            throw invalid("groupSize", "Số khách cần từ 1 đến 50 người.");
        }
        int groupSize = form.groupSize();
        String phone = normalizedPhone(form.phone());
        SessionSlot slot = form.slot();
        var resolved = resolveTarget(form.target(), date, groupSize);
        Tour tour = resolved.tour();
        BigDecimal unitPrice = tour != null ? tour.content().price() : null;
        BigDecimal totalPrice = unitPrice != null && unitPrice.signum() > 0
                ? unitPrice.multiply(BigDecimal.valueOf(groupSize))
                : null;
        return new ValidatedInput(date, groupSize, phone, slot, resolved.target(), unitPrice, totalPrice);
    }

    private String storeDemo(BookingForm form, UUID token, Long customerUserId) {
        var v = validateBookingInput(form);
        String reference = "LN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(Locale.ROOT);
        long id = DEMO_SEQ.incrementAndGet();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        Booking booking = new Booking(
                id, reference, form.fullName(), v.phone(), nullable(form.email()),
                v.date(), v.groupSize(), nullable(form.note()),
                v.target().tourId(), v.target().destinationId(), v.target().title(),
                BookingStatus.PENDING, 1, now, null, null,
                v.slot(), v.unitPrice(), v.totalPrice());
        List<Booking.Event> history = new CopyOnWriteArrayList<>();
        history.add(new Booking.Event(Booking.EventType.RECEIVED, null, BookingStatus.PENDING, null,
                "Khách gửi yêu cầu đặt tour.", now));
        DEMO_BOOKINGS.put(id, new DemoBookingRecord(booking, customerUserId, history));
        DEMO_BY_REF.put(reference, id);
        DEMO_BY_TOKEN.put(token.toString(), id);
        return reference;
    }

    private String storeDb(BookingForm form, UUID token, Long customerUserId) {
        var v = validateBookingInput(form);
        String reference = "LN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(Locale.ROOT);
        long id = bookings.create(new Booking.NewRequest(
                reference, token, form.fullName(), v.phone(), nullable(form.email()),
                v.date(), v.groupSize(), nullable(form.note()), v.target(),
                v.slot(), v.unitPrice(), v.totalPrice(), BookingStatus.PENDING, customerUserId));
        bookings.log(id, Booking.EventType.RECEIVED, null, null, null, null);
        return reference;
    }

    public List<Booking.CustomerBookingView> findForCustomer(long customerUserId) {
        if (!available()) {
            return DEMO_BOOKINGS.values().stream()
                    .filter(r -> Objects.equals(r.customerUserId(), customerUserId))
                    .map(r -> {
                        var b = r.booking();
                        boolean canCancel = !b.archived() && !b.status().terminal();
                        return new Booking.CustomerBookingView(
                                b.id(), b.reference(), b.fullName(), b.phone(), b.targetTitle(),
                                b.tourId(), b.visitDate(), b.sessionSlot(), b.groupSize(),
                                b.unitPrice(), b.totalPrice(), b.status(), b.archived(),
                                canCancel, canCancel ? "" : "Đơn đã kết thúc hoặc đã hủy.");
                    })
                    .sorted((a, b) -> Long.compare(b.id(), a.id()))
                    .toList();
        }
        return bookings.findByCustomer(customerUserId, seasons.today());
    }

    @Transactional
    public String cancelByCustomer(long bookingId, long customerUserId, String customerEmail) {
        String cleanEmail = customerEmail == null ? "" : customerEmail.strip().toLowerCase(Locale.ROOT);
        if (!available()) {
            var record = DEMO_BOOKINGS.get(bookingId);
            if (record == null) {
                throw new IllegalArgumentException("Không tìm thấy đơn đặt tour.");
            }
            if (!Objects.equals(record.customerUserId(), customerUserId)) {
                throw new AccessDeniedException("Đơn này không thuộc tài khoản đang đăng nhập.");
            }
            var b = record.booking();
            if (b.archived() || b.status().terminal()) {
                throw new IllegalArgumentException("Đơn này đã ở trạng thái không thể hủy.");
            }
            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            Booking cancelled = new Booking(
                    b.id(), b.reference(), b.fullName(), b.phone(), b.email(),
                    b.visitDate(), b.groupSize(), b.note(), b.tourId(), b.destinationId(),
                    b.targetTitle(), BookingStatus.CANCELLED, b.revision() + 1,
                    b.createdAt(), now, b.archivedAt(), b.sessionSlot(), b.unitPrice(), b.totalPrice());
            updateDemoBooking(bookingId, cancelled, new Booking.Event(
                    Booking.EventType.STATUS_CHANGED, b.status(), BookingStatus.CANCELLED,
                    cleanEmail, "Khách tự hủy đơn trên tài khoản cá nhân.", now));
            return b.reference();
        }

        var booking = bookings.lock(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn đặt tour."));
        Long ownerId = bookings.findCustomerUserId(bookingId).orElse(null);
        if (ownerId == null || !ownerId.equals(customerUserId)) {
            throw new AccessDeniedException("Đơn này không thuộc tài khoản đang đăng nhập.");
        }
        if (booking.archived() || booking.status().terminal()) {
            throw new IllegalArgumentException("Đơn này đã ở trạng thái không thể hủy.");
        }
        if (bookings.transition(booking, BookingStatus.CANCELLED, customerUserId) != 1) {
            throw new org.springframework.dao.OptimisticLockingFailureException("Đơn vừa được cập nhật, vui lòng thử lại.");
        }
        bookings.log(booking.id(), Booking.EventType.STATUS_CHANGED, booking.status(), customerUserId,
                cleanEmail, "Khách tự hủy đơn trên tài khoản cá nhân.");
        return booking.reference();
    }

    public boolean receiptExists(String reference) {
        if (reference == null || !reference.matches("LN-[A-F0-9]{20}")) {
            return false;
        }
        return available() ? bookings.referenceExists(reference) : DEMO_BY_REF.containsKey(reference);
    }

    public Optional<Booking.ReceiptView> receipt(String reference) {
        if (reference == null || !reference.matches("LN-[A-F0-9]{20}")) {
            return Optional.empty();
        }
        if (!available()) {
            Long id = DEMO_BY_REF.get(reference);
            if (id == null || !DEMO_BOOKINGS.containsKey(id)) {
                return Optional.empty();
            }
            var b = DEMO_BOOKINGS.get(id).booking();
            return Optional.of(new Booking.ReceiptView(
                    b.reference(), b.targetTitle(), b.visitDate(), b.sessionSlot(),
                    b.groupSize(), b.totalPrice(), b.status()));
        }
        return bookings.receiptView(reference);
    }

    public Optional<Booking.PublicLookupView> lookupPublic(String reference, String phone) {
        if (reference == null || phone == null) {
            return Optional.empty();
        }
        String cleanRef = reference.strip().toUpperCase(Locale.ROOT);
        if (!cleanRef.matches("LN-[A-F0-9]{20}")) {
            throw invalid("reference", "Mã yêu cầu cần theo định dạng LN-... (23 ký tự).");
        }
        String cleanPhone = normalizedPhone(phone).replace("+", "");
        if (!available()) {
            Long id = DEMO_BY_REF.get(cleanRef);
            if (id == null || !DEMO_BOOKINGS.containsKey(id)) {
                return Optional.empty();
            }
            var b = DEMO_BOOKINGS.get(id).booking();
            if (!b.phone().replace("+", "").equals(cleanPhone)) {
                return Optional.empty();
            }
            return Optional.of(new Booking.PublicLookupView(
                    b.reference(), b.targetTitle(), b.visitDate(), b.sessionSlot(),
                    b.groupSize(), b.unitPrice(), b.totalPrice(), b.status()));
        }
        return bookings.lookupPublic(cleanRef, cleanPhone);
    }

    void requireAvailableTarget(Booking booking, Optional<Booking.Link> currentLink) {
        if (!booking.hasTarget()) {
            return;
        }
        var unavailable = "Tour hoặc địa điểm của yêu cầu đã ngừng hiển thị.";
        var link = currentLink.filter(Booking.Link::published)
                .orElseThrow(() -> invalid("target", unavailable));
        String prefix = booking.tourId() != null ? "tour:" : "dia-diem:";
        var current = resolveTarget(prefix + link.slug(), booking.visitDate(), booking.groupSize());
        if (!Objects.equals(booking.tourId(), current.target().tourId())
                || !Objects.equals(booking.destinationId(), current.target().destinationId())) {
            throw invalid("target", unavailable);
        }
    }

    private ResolvedTarget resolveTarget(String chosen, LocalDate date, int groupSize) {
        if (chosen.isEmpty()) {
            return new ResolvedTarget(new Booking.Target(null, null, "Tư vấn chung"), null);
        }
        if (!chosen.matches("(?:tour|dia-diem):[a-z0-9]+(?:-[a-z0-9]+)*")) {
            throw invalid("target", "Chọn một tour hoặc địa điểm hợp lệ.");
        }
        String slug = chosen.substring(chosen.indexOf(':') + 1);
        if (slug.length() > 100) {
            throw invalid("target", "Chọn một tour hoặc địa điểm hợp lệ.");
        }
        if (chosen.startsWith("tour:")) {
            var tour = tours.detail(slug).orElseThrow(() -> invalid("target", "Tour đã ngừng hiển thị. Hãy chọn tour khác.")).tour();
            var result = availability.check(tour, date, groupSize);
            if (!result.valid()) {
                var field = switch (result.rejection()) {
                    case ITINERARY, LOCKED -> "target";
                    case DATE -> "visitDate";
                    case GROUP -> "groupSize";
                };
                throw invalid(field, result.message());
            }
            return new ResolvedTarget(new Booking.Target(tour.id(), null, tour.content().title()), tour);
        }
        var place = destinations.referenceForBooking(slug)
                .orElseThrow(() -> invalid("target", "Địa điểm đã ngừng hiển thị. Hãy chọn địa điểm khác."));
        return new ResolvedTarget(new Booking.Target(null, place.id(), place.title()), null);
    }

    private static UUID bookingToken(String value) {
        try {
            var token = UUID.fromString(value);
            if (token.toString().equalsIgnoreCase(value)) {
                return token;
            }
        } catch (IllegalArgumentException ignored) {
        }
        throw invalid("token", "Tải lại biểu mẫu rồi gửi yêu cầu.");
    }

    public static String normalizedPhone(String value) {
        var digits = value.replaceAll("[^0-9]", "");
        if (!value.matches("\\+?[0-9(). -]+") || digits.length() < 8 || digits.length() > 15) {
            throw invalid("phone", "Nhập số điện thoại từ 8 đến 15 chữ số.");
        }
        return value.startsWith("+") ? "+" + digits : digits;
    }

    private static String nullable(String value) {
        return value.isEmpty() ? null : value;
    }

    private static InvalidBooking invalid(String field, String message) {
        return new InvalidBooking(field, message);
    }

    private record ResolvedTarget(Booking.Target target, Tour tour) {}

    private record ValidatedInput(LocalDate date, int groupSize, String phone, SessionSlot slot,
                                  Booking.Target target, BigDecimal unitPrice, BigDecimal totalPrice) {}

    public static class InvalidBooking extends IllegalArgumentException {
        private final String field;

        public InvalidBooking(String field, String message) {
            super(message);
            this.field = field;
        }

        public String field() {
            return field;
        }
    }
}
