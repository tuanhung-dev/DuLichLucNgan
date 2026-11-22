package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.lucngan.dto.Booking;
import vn.edu.lucngan.dto.BookingForm;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.repository.BookingRepository;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final TourCatalog tours;
    private final DestinationCatalog destinations;
    private final SeasonVisitService seasons;
    private final TourAvailability availability;

    public BookingService(BookingRepository bookings, TourCatalog tours, DestinationCatalog destinations,
                          SeasonVisitService seasons, TourAvailability availability) {
        this.bookings = bookings;
        this.tours = tours;
        this.destinations = destinations;
        this.seasons = seasons;
        this.availability = availability;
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
                .filter(tour -> TourAvailability.status(tour, season).planningAvailable())
                .map(tour -> new Booking.Choice("tour:" + tour.slug(),
                        tour.content().title() + " · " + tour.content().groupLabel(), tour.content().minGroup()))
                .toList();
        var placeChoices = destinations.references().stream()
                .map(place -> new Booking.Choice("dia-diem:" + place.slug(), place.title(), 1)).toList();
        return new Booking.Choices(tourChoices, placeChoices);
    }

    @Transactional
    public String submit(BookingForm form) {
        UUID token = bookingToken(form.token());
        return bookings.referenceForUpdate(token).orElseGet(() -> store(form, token));
    }

    public boolean receiptExists(String reference) {
        return reference != null && reference.matches("LN-[A-F0-9]{20}") && available() && bookings.referenceExists(reference);
    }

    void requireAvailableTarget(Booking booking, Optional<Booking.Link> currentLink) {
        if (!booking.hasTarget()) {
            return;
        }
        var unavailable = "Tour hoặc địa điểm của yêu cầu đã ngừng hiển thị.";
        var link = currentLink.filter(Booking.Link::published)
                .orElseThrow(() -> invalid("target", unavailable));
        String prefix = booking.tourId() != null ? "tour:" : "dia-diem:";
        var current = target(prefix + link.slug(), booking.visitDate(), booking.groupSize());
        if (!Objects.equals(booking.tourId(), current.tourId())
                || !Objects.equals(booking.destinationId(), current.destinationId())) {
            throw invalid("target", unavailable);
        }
    }

    private String store(BookingForm form, UUID token) {
        LocalDate date;
        try {
            date = LocalDate.parse(form.visitDate());
        } catch (DateTimeParseException exception) {
            throw invalid("visitDate", "Chọn ngày tham quan hợp lệ.");
        }
        if (date.getYear() > 9999 || date.isBefore(seasons.today())) {
            throw invalid("visitDate", "Chọn ngày tham quan từ hôm nay theo giờ Việt Nam.");
        }
        if (form.groupSize() == null || form.groupSize() < 1) {
            throw invalid("groupSize", "Số người cần từ 1 trở lên.");
        }
        String phone = normalizedPhone(form.phone());
        var target = target(form.target(), date, form.groupSize());
        String reference = "LN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(Locale.ROOT);
        long id = bookings.create(new Booking.NewRequest(reference, token, form.fullName(), phone, nullable(form.email()),
                date, form.groupSize(), nullable(form.note()), target));
        bookings.log(id, Booking.EventType.RECEIVED, null, null, null, null);
        return reference;
    }

    private Booking.Target target(String chosen, LocalDate date, int groupSize) {
        if (chosen.isEmpty()) {
            return new Booking.Target(null, null, "Tư vấn chung");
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
                    case ITINERARY -> "target";
                    case DATE -> "visitDate";
                    case GROUP -> "groupSize";
                };
                throw invalid(field, result.message());
            }
            return new Booking.Target(tour.id(), null, tour.content().title());
        }
        var place = destinations.referenceForBooking(slug)
                .orElseThrow(() -> invalid("target", "Địa điểm đã ngừng hiển thị. Hãy chọn địa điểm khác."));
        return new Booking.Target(null, place.id(), place.title());
    }

    private static UUID bookingToken(String value) {
        try {
            var token = UUID.fromString(value);
            if (token.toString().equalsIgnoreCase(value)) {
                return token;
            }
        } catch (IllegalArgumentException ignored) {
            // The form uses canonical UUID strings.
        }
        throw invalid("token", "Tải lại biểu mẫu rồi gửi yêu cầu.");
    }

    private static String normalizedPhone(String value) {
        var digits = value.replaceAll("[^0-9]", "");
        if (!value.matches("\\+?[0-9(). -]+") || digits.length() < 8 || digits.length() > 15) {
            throw invalid("phone", "Nhập số điện thoại từ 8 đến 15 chữ số, có thể dùng dấu + ở đầu.");
        }
        return value.startsWith("+") ? "+" + digits : digits;
    }

    private static String nullable(String value) {
        return value.isEmpty() ? null : value;
    }

    private static InvalidBooking invalid(String field, String message) {
        return new InvalidBooking(field, message);
    }

    public static class InvalidBooking extends IllegalArgumentException {
        private final String field;

        InvalidBooking(String field, String message) {
            super(message);
            this.field = field;
        }

        public String field() {
            return field;
        }
    }
}
