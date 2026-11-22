package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import vn.edu.lucngan.dto.Booking;
import vn.edu.lucngan.dto.BookingForm;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.repository.BookingRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingFlowsTest {
    private static final LocalDate DATE = LocalDate.of(2027, 6, 12);
    private static final String ADMIN = "admin@example.org";
    private final BookingRepository repository = mock(BookingRepository.class);
    private final AdminAccountRepository accounts = mock(AdminAccountRepository.class);
    private final TourCatalog tours = mock(TourCatalog.class);
    private final DestinationCatalog destinations = mock(DestinationCatalog.class);
    private final SeasonVisitService seasons = mock(SeasonVisitService.class);
    private final BookingService service = new BookingService(repository, tours, destinations, seasons, new TourAvailability(seasons));
    private final BookingAdminService management = new BookingAdminService(repository, accounts, service);

    @Test
    void storesPublishedDestinationAndWritesInitialHistory() {
        when(seasons.today()).thenReturn(DATE);
        when(destinations.referenceForBooking("ho-khuon-than"))
                .thenReturn(Optional.of(new Destination.Reference(3, "ho-khuon-than", "Hồ Khuôn Thần")));
        var sent = org.mockito.ArgumentCaptor.forClass(Booking.NewRequest.class);
        when(repository.create(any())).thenReturn(12L);

        String code = service.submit(form("dia-diem:ho-khuon-than", 4, UUID.randomUUID()));

        assertThat(code).matches("LN-[0-9A-F]{20}");
        verify(repository).create(sent.capture());
        var saved = sent.getValue();
        assertThat(saved.target()).isEqualTo(new Booking.Target(null, 3, "Hồ Khuôn Thần"));
        assertThat(saved.phone()).isEqualTo("0912345678");
        assertThat(saved.email()).isNull();
        verify(repository).log(12, Booking.EventType.RECEIVED, null, null, null, null);
    }

    @Test
    void retryReturnsExistingReference() {
        var token = UUID.randomUUID();
        when(repository.referenceForUpdate(token)).thenReturn(Optional.of("LN-ABCDEF0123456789ABCD"));

        assertThat(service.submit(form("tour:old-tour", 4, token))).isEqualTo("LN-ABCDEF0123456789ABCD");

        verify(repository, never()).create(any());
    }

    @Test
    void checksSeasonGroupSizeAndHiddenTargetsOnSubmit() {
        when(seasons.today()).thenReturn(DATE);
        var tour = TourDemo.TOURS.get(0);
        when(tours.detail(tour.tour().slug())).thenReturn(Optional.of(tour));

        assertThatThrownBy(() -> service.submit(form("tour:" + tour.tour().slug(), 11, UUID.randomUUID())))
                .isInstanceOfSatisfying(BookingService.InvalidBooking.class, problem -> assertThat(problem.field()).isEqualTo("groupSize"));
        assertThatThrownBy(() -> service.submit(form("tour:" + tour.tour().slug(), 3, UUID.randomUUID())))
                .isInstanceOfSatisfying(BookingService.InvalidBooking.class, problem -> assertThat(problem.field()).isEqualTo("visitDate"));
        var schedule = new SeasonSchedule(DATE, DATE.plusDays(2), "https://example.org/test");
        when(seasons.publishedScheduleAt(DATE)).thenReturn(Optional.of(schedule));
        when(repository.create(any())).thenReturn(2L);
        assertThat(service.submit(form("tour:" + tour.tour().slug(), 3, UUID.randomUUID()))).startsWith("LN-");

        when(tours.detail(tour.tour().slug())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.submit(form("tour:" + tour.tour().slug(), 3, UUID.randomUUID())))
                .isInstanceOfSatisfying(BookingService.InvalidBooking.class, problem -> assertThat(problem.field()).isEqualTo("target"));
    }

    @Test
    void administratorsSeeTransitionHistoryAndStaleRevisionIsRejected() {
        when(seasons.today()).thenReturn(DATE);
        when(accounts.activeAdminId(ADMIN)).thenReturn(Optional.of(4L));
        var waiting = booking(BookingStatus.PENDING, 0);
        when(repository.lock(9)).thenReturn(Optional.of(waiting));
        var tour = TourDemo.TOURS.get(0);
        String slug = tour.tour().slug();
        when(repository.targetLink(waiting)).thenReturn(Optional.of(new Booking.Link(slug, PublicationStatus.PUBLISHED)));
        when(tours.detail(slug)).thenReturn(Optional.of(tour));
        when(seasons.publishedScheduleAt(DATE)).thenReturn(Optional.of(new SeasonSchedule(DATE, DATE, "https://example.org/test")));
        when(repository.transition(waiting, BookingStatus.CONFIRMED, 4)).thenReturn(1);

        management.transition(9, 0, BookingStatus.CONFIRMED, ADMIN, "Đã gọi lại");
        verify(repository).log(9, Booking.EventType.STATUS_CHANGED, BookingStatus.PENDING, 4L, ADMIN, "Đã gọi lại");

        var confirmed = booking(BookingStatus.CONFIRMED, 1);
        when(repository.lock(9)).thenReturn(Optional.of(confirmed));
        assertThatThrownBy(() -> management.transition(9, 0, BookingStatus.CANCELLED, ADMIN, ""))
                .isInstanceOf(OptimisticLockingFailureException.class);
        assertThatThrownBy(() -> management.archive(9, 1, ADMIN, ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> management.transition(9, 1, BookingStatus.COMPLETED, "user@example.org", ""))
                .isInstanceOf(AccessDeniedException.class);

        var terminal = booking(BookingStatus.CANCELLED, 2);
        when(repository.lock(9)).thenReturn(Optional.of(terminal));
        when(repository.archive(terminal, 4)).thenReturn(1);
        management.archive(9, 2, ADMIN, "Đã kết thúc");
        verify(repository).log(9, Booking.EventType.ARCHIVED, BookingStatus.CANCELLED, 4L, ADMIN, "Đã kết thúc");
    }

    @Test
    void bookingActionsRespectVisitDate() {
        var pending = booking(BookingStatus.PENDING, 0);
        var confirmed = booking(BookingStatus.CONFIRMED, 1);
        assertThat(pending.nextStatuses(pending.visitDate().plusDays(1))).containsExactly(BookingStatus.CANCELLED);
        assertThat(pending.nextStatuses(pending.visitDate())).contains(BookingStatus.CONFIRMED);
        assertThat(confirmed.nextStatuses(confirmed.visitDate().minusDays(1))).containsExactly(BookingStatus.CANCELLED);
        assertThat(confirmed.nextStatuses(confirmed.visitDate())).contains(BookingStatus.COMPLETED);
    }

    @Test
    void rejectsInvalidDatesWhenPostingActionsDirectly() {
        when(accounts.activeAdminId(ADMIN)).thenReturn(Optional.of(4L));
        var pending = booking(BookingStatus.PENDING, 0);
        var confirmed = booking(BookingStatus.CONFIRMED, 1);
        when(repository.lock(9)).thenReturn(Optional.of(pending), Optional.of(confirmed));
        when(seasons.today()).thenReturn(DATE.plusDays(1), DATE.minusDays(1));

        assertThatThrownBy(() -> management.transition(9, 0, BookingStatus.CONFIRMED, ADMIN, ""))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("đã qua");
        assertThatThrownBy(() -> management.transition(9, 1, BookingStatus.COMPLETED, ADMIN, ""))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("từ ngày tham quan");
        verify(repository, never()).transition(any(), any(), anyLong());
    }

    @Test
    void confirmationRechecksPublishedTourAndCalendar() {
        when(seasons.today()).thenReturn(DATE);
        when(accounts.activeAdminId(ADMIN)).thenReturn(Optional.of(4L));
        var pending = booking(BookingStatus.PENDING, 0);
        var tour = TourDemo.TOURS.get(0);
        String slug = tour.tour().slug();
        when(repository.lock(9)).thenReturn(Optional.of(pending));
        when(repository.find(9)).thenReturn(Optional.of(pending));
        when(repository.targetLink(pending)).thenReturn(Optional.of(new Booking.Link(slug, PublicationStatus.ARCHIVED)),
                Optional.of(new Booking.Link(slug, PublicationStatus.ARCHIVED)),
                Optional.of(new Booking.Link(slug, PublicationStatus.PUBLISHED)));
        when(tours.detail(slug)).thenReturn(Optional.of(tour));

        var before = management.detail(9).orElseThrow();
        assertThat(before.actions()).containsExactly(BookingStatus.CANCELLED);
        assertThat(before.confirmationIssue()).contains("ngừng hiển thị");
        assertThatThrownBy(() -> management.transition(9, 0, BookingStatus.CONFIRMED, ADMIN, ""))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("ngừng hiển thị");
        assertThatThrownBy(() -> management.transition(9, 0, BookingStatus.CONFIRMED, ADMIN, ""))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("ngoài khoảng mùa vải");
        verify(repository, never()).transition(any(), any(), anyLong());
    }

    private static BookingForm form(String target, int guests, UUID token) {
        return new BookingForm(target, "Khách thử", "0912-345-678", "", DATE.toString(), guests, "", token.toString());
    }

    private static Booking booking(BookingStatus status, int revision) {
        return new Booking(9, "LN-ABCDEF0123456789ABCD", "Khách thử", "0912345678", null, DATE, 2,
                null, 1, null, "Tour khi gửi", status, revision, LocalDateTime.of(2027, 6, 11, 3, 20), null, null);
    }
}
