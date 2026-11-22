package vn.edu.lucngan.controller.admin;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.service.BookingAdminService;

@Controller
@RequestMapping("/admin/dang-ky-tham-quan")
public class BookingAdminController {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookingAdminController.class);
    private static final String ROOT = "redirect:/admin/dang-ky-tham-quan";
    private final BookingAdminService bookings;

    public BookingAdminController(BookingAdminService bookings) {
        this.bookings = bookings;
    }

    @GetMapping
    public String list(@RequestParam(name = "q", defaultValue = "") String query,
                       @RequestParam(name = "status", defaultValue = "") String status,
                       @RequestParam(name = "tuNgay", defaultValue = "") String from,
                       @RequestParam(name = "denNgay", defaultValue = "") String to,
                       @RequestParam(name = "luuTru", defaultValue = "false") boolean archived,
                       @RequestParam(name = "trang", defaultValue = "1") int page,
                       Principal principal, Model model) {
        boolean ready = bookings.available();
        model.addAttribute("ready", ready);
        if (!ready) {
            return "admin/bookings/index";
        }
        bookings.requireActiveAdmin(principal.getName());
        query = query.strip();
        if (query.length() > 120 || from.length() > 10 || to.length() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var chosen = Arrays.stream(BookingStatus.values()).filter(option -> option.name().equals(status))
                .findFirst().orElse(null);
        model.addAttribute("query", query);
        model.addAttribute("statusOptions", BookingStatus.values());
        model.addAttribute("selectedStatus", chosen == null ? "" : chosen.name());
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("archived", archived);
        model.addAttribute("today", bookings.today());
        try {
            var start = parseDate(from);
            var end = parseDate(to);
            if (start != null && end != null && start.isAfter(end)) {
                throw new IllegalArgumentException("Ngày bắt đầu cần trước hoặc trùng ngày kết thúc.");
            }
            model.addAttribute("results", bookings.search(query, chosen, start, end, archived, page));
        } catch (IllegalArgumentException exception) {
            model.addAttribute("filterError", exception.getMessage());
            model.addAttribute("results", CatalogPage.from(List.of(), 1, 12));
        }
        return "admin/bookings/index";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") long id, Principal principal, Model model) {
        requireReady();
        bookings.requireActiveAdmin(principal.getName());
        var detail = bookings.detail(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("booking", detail.booking());
        model.addAttribute("target", detail.target());
        model.addAttribute("history", detail.history());
        model.addAttribute("actions", detail.actions());
        model.addAttribute("today", detail.today());
        model.addAttribute("confirmationIssue", detail.confirmationIssue());
        return "admin/bookings/detail";
    }

    @PostMapping("/{id}/trang-thai")
    public String transition(@PathVariable("id") long id, @RequestParam("revision") int revision,
                             @RequestParam("target") BookingStatus target,
                             @RequestParam(name = "note", defaultValue = "") String note,
                             Principal principal, RedirectAttributes flash) {
        return update(id, flash, () -> bookings.transition(id, revision, target, principal.getName(), note),
                "Đã cập nhật trạng thái yêu cầu.");
    }

    @PostMapping("/{id}/luu-tru")
    public String archive(@PathVariable("id") long id, @RequestParam("revision") int revision,
                          @RequestParam(name = "note", defaultValue = "") String note,
                          Principal principal, RedirectAttributes flash) {
        return update(id, flash, () -> bookings.archive(id, revision, principal.getName(), note), "Đã lưu trữ yêu cầu.");
    }

    private String update(long id, RedirectAttributes flash, Runnable action, String success) {
        requireReady();
        try {
            action.run();
            flash.addFlashAttribute("notice", success);
        } catch (OptimisticLockingFailureException | IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        } catch (DataAccessException exception) {
            LOGGER.warn("Could not update a visit booking: {}", exception.getClass().getSimpleName());
            flash.addFlashAttribute("error", "Chưa lưu được thay đổi. Hãy tải lại trang và thử lại.");
        }
        return ROOT + "/" + id;
    }

    private void requireReady() {
        if (!bookings.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static LocalDate parseDate(String input) {
        if (input.isEmpty()) {
            return null;
        }
        try {
            var date = LocalDate.parse(input);
            if (date.getYear() >= 1 && date.getYear() <= 9999) {
                return date;
            }
        } catch (DateTimeParseException ignored) {
            // The filter expects calendar dates.
        }
        throw new IllegalArgumentException("Chọn khoảng ngày tham quan hợp lệ.");
    }
}
