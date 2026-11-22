package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import vn.edu.lucngan.dto.ManagedTour;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.dto.TourStopForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.TourRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TourModuleTest {
    private final Tour.Detail seasonal = TourDemo.TOURS.get(0);

    @Test
    void seasonalTourUsesPublishedScheduleAndChecksBothDayAndGroup() {
        var seasons = mock(SeasonVisitService.class);
        var start = LocalDate.of(2027, 6, 1);
        var end = start.plusDays(14);
        var schedule = new SeasonSchedule(start, end, "https://example.org/lich-thu");
        when(seasons.today()).thenReturn(start.minusDays(3));
        when(seasons.publishedScheduleAt(start)).thenReturn(Optional.of(schedule));
        when(seasons.publishedScheduleAt(end)).thenReturn(Optional.of(schedule));
        var planner = new TourAvailability(seasons);
        var tour = seasonal.tour();

        assertThat(TourAvailability.status(tour, Optional.empty())).isEqualTo(TourAvailability.Status.WAITING_FOR_SEASON);
        assertThat(TourAvailability.status(tour, Optional.of(schedule))).isEqualTo(TourAvailability.Status.AVAILABLE);
        assertThat(planner.check(tour, start, 2).valid()).isTrue();
        assertThat(planner.check(tour, end, 10).valid()).isTrue();
        assertThat(planner.check(tour, start, 11).valid()).isFalse();
        assertThat(planner.check(tour, end.plusDays(1), 5).valid()).isFalse();
        assertThat(planner.check(tour, start.minusDays(4), 5).valid()).isFalse();

        var blocked = new Tour(tour.id(), tour.slug(), tour.content(), tour.cover(), true);
        assertThat(TourAvailability.status(blocked, Optional.of(schedule))).isEqualTo(TourAvailability.Status.UPDATING);
        assertThat(planner.check(blocked, start, 5).valid()).isFalse();
        assertThat(planner.check(TourDemo.TOURS.get(1).tour(), end.plusDays(1), 5).valid()).isTrue();
    }

    @Test
    void draftStopsAreSortedAndPublicationRejectsHiddenDestinations() {
        var repository = mock(TourRepository.class);
        var editor = editor(repository);
        var tour = seasonal.tour();
        var first = seasonal.stops().get(0).stop();
        var initial = new ManagedTour(tour.id(), tour.slug(), PublicationStatus.PUBLISHED, 2, tour.content(),
                null, null, null);
        when(repository.lock(tour.id())).thenReturn(Optional.of(initial));
        when(repository.stops(tour.id())).thenReturn(List.of(first));

        var secondDay = new TourStopForm(2, 30, null, "Ghé cửa hàng", null);
        editor.saveStop(tour.id(), 2, null, secondDay);
        verify(repository).saveDraft(tour.id(), new Tour.Draft(tour.content(), List.of(first,
                new Tour.Stop(2, 30, null, "Ghé cửa hàng", null))));
        when(repository.isPublishedDestination(first.destinationId())).thenReturn(true, false);
        assertThatThrownBy(() -> editor.saveStop(tour.id(), 2, null, TourStopForm.from(first)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("đã được dùng");
        assertThatThrownBy(() -> editor.publish(tour.id(), 2))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("bị ẩn");
        assertThatThrownBy(() -> editor.publish(tour.id(), 1))
                .isInstanceOf(OptimisticLockingFailureException.class);
    }

    @SuppressWarnings("unchecked")
    private static TourEditor editor(TourRepository repository) {
        var manager = mock(PlatformTransactionManager.class);
        when(manager.getTransaction(any())).thenAnswer(invocation -> new SimpleTransactionStatus());
        ObjectProvider<PlatformTransactionManager> provider = mock(ObjectProvider.class);
        when(provider.getObject()).thenReturn(manager);
        return new TourEditor(repository, mock(LocalImageStorage.class), provider);
    }
}
