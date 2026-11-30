package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.dto.Tour;

@Service
public class TourAvailability {
    private final SeasonVisitService seasons;
    private final ObjectProvider<TourLockService> locksProvider;

    public TourAvailability(SeasonVisitService seasons) {
        this(seasons, null);
    }

    @Autowired
    public TourAvailability(SeasonVisitService seasons, ObjectProvider<TourLockService> locksProvider) {
        this.seasons = seasons;
        this.locksProvider = locksProvider;
    }

    public static Status status(Tour tour, Optional<SeasonSchedule> upcoming) {
        if (tour.itineraryUnavailable()) {
            return Status.UPDATING;
        }
        return tour.content().lycheeOnly() && upcoming.isEmpty() ? Status.WAITING_FOR_SEASON : Status.AVAILABLE;
    }

    public Status statusWithLock(Tour tour, Optional<SeasonSchedule> upcoming) {
        var locks = locksProvider == null ? null : locksProvider.getIfAvailable();
        if (locks != null && locks.checkTourDisplayLock(tour.id()).locked()) {
            return Status.LOCKED;
        }
        return status(tour, upcoming);
    }

    public Check check(Tour tour, LocalDate plannedDate, int groupSize) {
        var locks = locksProvider == null ? null : locksProvider.getIfAvailable();
        if (locks != null) {
            var displayLock = locks.checkTourDisplayLock(tour.id());
            if (displayLock.locked()) {
                return new Check(false, displayLock.reason(), Rejection.LOCKED);
            }
        }
        if (tour.itineraryUnavailable()) {
            return new Check(false, "Lịch trình đang cập nhật. Hãy chọn tour khác.", Rejection.ITINERARY);
        }
        if (plannedDate == null || plannedDate.getYear() > 9999 || plannedDate.isBefore(seasons.today())) {
            return new Check(false, "Chọn ngày tham quan từ hôm nay trở đi.", Rejection.DATE);
        }
        var info = tour.content();
        if (groupSize < 1 || groupSize > 50) {
            return new Check(false, "Số khách cần từ 1 đến 50 người.", Rejection.GROUP);
        }
        if (info.lycheeOnly() && seasons.publishedScheduleAt(plannedDate).isEmpty()) {
            return new Check(false, "Ngày đã chọn nằm ngoài lịch mùa vải đã công bố.", Rejection.DATE);
        }
        return new Check(true, "Hợp lệ.");
    }

    public enum Status {
        AVAILABLE("Đang mở đặt"),
        WAITING_FOR_SEASON("Chờ công bố lịch mùa vải"),
        UPDATING("Đang cập nhật lịch trình"),
        LOCKED("Tạm khóa");

        private final String label;
        Status(String label) { this.label = label; }
        public String label() { return label; }
        public boolean planningAvailable() { return this == AVAILABLE; }
    }

    public enum Rejection { ITINERARY, DATE, GROUP, LOCKED }

    public record Check(boolean valid, String message, Rejection rejection) {
        public Check(boolean valid, String message) {
            this(valid, message, null);
        }
    }
}
