package vn.edu.lucngan.service;

import java.time.LocalDate;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.repository.SeasonAdminRepository;

@Service
public class SeasonAdminService {
    private final SeasonAdminRepository repository;

    public SeasonAdminService(SeasonAdminRepository repository) {
        this.repository = repository;
    }

    public void saveSchedule(Integer id, LocalDate start, LocalDate end, String source) {
        if (start == null || end == null || start.isAfter(end) || start.getYear() < 1 || end.getYear() > 9999) {
            throw new IllegalArgumentException("Nhập khoảng ngày hợp lệ. Ngày kết thúc phải từ ngày bắt đầu trở đi.");
        }
        var url = source.strip();
        if (url.length() > 1500 || !SeasonSchedule.isHttpsSource(url)) {
            throw new IllegalArgumentException("Nhập đường dẫn HTTPS tới nguồn đã công bố lịch.");
        }
        if (repository.saveSchedule(id, start, end, url) == 0) {
            throw new IllegalArgumentException("Lịch đã thay đổi. Hãy tải lại trang.");
        }
    }
}
