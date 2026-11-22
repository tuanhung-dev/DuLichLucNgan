package vn.edu.lucngan.controller;

import jakarta.validation.Valid;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.Booking;
import vn.edu.lucngan.dto.BookingForm;
import vn.edu.lucngan.service.BookingService;

@Controller
public class BookingController {
    private static final Logger LOGGER = LoggerFactory.getLogger(BookingController.class);
    private static final String ROOT = "/dang-ky-tham-quan";
    private final BookingService bookings;

    public BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    @GetMapping(ROOT)
    public String form(@RequestParam(name = "tour", defaultValue = "") String tour,
                       @RequestParam(name = "diaDiem", defaultValue = "") String place,
                       @RequestParam(name = "ngay", defaultValue = "") String date,
                       @RequestParam(name = "soNguoi", defaultValue = "") String group, Model model) {
        if ((!tour.isEmpty() && !place.isEmpty()) || !validSlug(tour) || !validSlug(place)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var selected = !tour.isEmpty() ? "tour:" + tour : !place.isEmpty() ? "dia-diem:" + place : "";
        var choices = bookings.choices();
        var request = new BookingForm(selected, "", "", "",
                date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") ? date : "",
                prefillGroup(group, choices.suggestedGroup(selected)), "", UUID.randomUUID().toString());
        model.addAttribute("form", request);
        return render(model, request, choices, bookings.available());
    }

    @PostMapping(ROOT)
    public String submit(@Valid @ModelAttribute("form") BookingForm form, BindingResult errors,
                         Model model, RedirectAttributes redirect) {
        if (!bookings.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        if (!errors.hasErrors()) {
            try {
                String reference = bookings.submit(form);
                redirect.addAttribute("ma", reference);
                return "redirect:" + ROOT + "/da-gui";
            } catch (BookingService.InvalidBooking exception) {
                errors.rejectValue(exception.field(), "booking.invalid", exception.getMessage());
            } catch (DataAccessException exception) {
                LOGGER.warn("Could not register a visit: {}", exception.getClass().getSimpleName());
                errors.reject("booking.store", "Chưa gửi được yêu cầu. Hãy thử lại trên biểu mẫu này.");
            }
        }
        return render(model, form, bookings.choices(), true);
    }

    @GetMapping(ROOT + "/da-gui")
    public String receipt(@RequestParam(name = "ma", defaultValue = "") String reference, Model model) {
        if (!bookings.receiptExists(reference)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("reference", reference);
        return "bookings/receipt";
    }

    private String render(Model model, BookingForm form, Booking.Choices choices, boolean available) {
        model.addAttribute("choices", choices);
        model.addAttribute("ready", available);
        model.addAttribute("today", bookings.today());
        model.addAttribute("unavailableTarget", !choices.contains(form.target()));
        return "bookings/form";
    }

    private static boolean validSlug(String slug) {
        return slug.isEmpty() || (slug.length() <= 100 && slug.matches("[a-z0-9]+(?:-[a-z0-9]+)*"));
    }

    private static int prefillGroup(String value, int suggested) {
        if (!value.matches("[0-9]{1,10}")) {
            return suggested;
        }
        try {
            return Math.max(1, Integer.parseInt(value));
        } catch (NumberFormatException exception) {
            return suggested;
        }
    }
}
