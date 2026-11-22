package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.dto.Tour;

@Service
public class TourAvailability {
    private final SeasonVisitService seasons;

    public TourAvailability(SeasonVisitService seasons) {
        this.seasons = seasons;
    }

    public static Status status(Tour tour, Optional<SeasonSchedule> upcoming) {
        if (tour.itineraryUnavailable()) {
            return Status.UPDATING;
        }
        return tour.content().lycheeOnly() && upcoming.isEmpty() ? Status.WAITING_FOR_SEASON : Status.AVAILABLE;
    }

    public Check check(Tour tour, LocalDate plannedDate, int groupSize) {
        if (tour.itineraryUnavailable()) {
            return new Check(false, "Lịch trình đang cập nhật. Hãy chọn tour khác hoặc kiểm tra lại sau.", Rejection.ITINERARY);
        }
        if (plannedDate == null || plannedDate.getYear() > 9999 || plannedDate.isBefore(seasons.today())) {
            return new Check(false, "Chọn ngày tham quan từ hôm nay theo giờ Việt Nam.", Rejection.DATE);
        }
        var info = tour.content();
        if (groupSize < info.minGroup() || (info.maxGroup() != null && groupSize > info.maxGroup())) {
            return new Check(false, "Số người cần phù hợp với quy mô đoàn. " + info.groupLabel() + ".", Rejection.GROUP);
        }
        if (info.lycheeOnly() && seasons.publishedScheduleAt(plannedDate).isEmpty()) {
            return new Check(false, "Ngày đã chọn nằm ngoài khoảng mùa vải đã công bố.", Rejection.DATE);
        }
        return new Check(true, "Ngày và số người phù hợp với điều kiện của tour.");
    }

    public enum Status {
        AVAILABLE("Có thể lên lịch"),
        WAITING_FOR_SEASON("Chờ công bố lịch mùa vải"),
        UPDATING("Đang cập nhật lịch trình");

        private final String label;
        Status(String label) { this.label = label; }
        public String label() { return label; }
        public boolean planningAvailable() { return this == AVAILABLE; }
    }

    public enum Rejection { ITINERARY, DATE, GROUP }

    public record Check(boolean valid, String message, Rejection rejection) {
        public Check(boolean valid, String message) {
            this(valid, message, null);
        }
    }
}
