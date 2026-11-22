package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.SeasonInquiryForm;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.repository.SeasonVisitRepository;

@Service
public class SeasonVisitService {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private final SeasonVisitRepository repository;

    public SeasonVisitService(SeasonVisitRepository repository) {
        this.repository = repository;
    }

    public Optional<SeasonSchedule> publishedSchedule() {
        return repository.findPublishedSchedule(today());
    }

    public Optional<SeasonSchedule> publishedScheduleAt(LocalDate date) {
        return repository.findPublishedScheduleAt(date);
    }

    public LocalDate today() {
        return LocalDate.now(VIETNAM);
    }

    public String scheduleLabel(SeasonSchedule schedule) {
        return schedule.startsOn().isAfter(today()) ? "Sắp tới" : "Đang trong lịch công bố";
    }

    public boolean acceptsInquiries() {
        return repository.acceptsInquiries();
    }

    public void submitInquiry(SeasonInquiryForm form) {
        repository.saveInquiry(form);
    }
}
