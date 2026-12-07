package vn.edu.lucngan.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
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
import vn.edu.lucngan.dto.TourLockState;
import vn.edu.lucngan.entity.SessionSlot;
import vn.edu.lucngan.service.BookingService;
import vn.edu.lucngan.service.CustomerAccountService;
import vn.edu.lucngan.service.SeasonVisitService;
import vn.edu.lucngan.service.TourCatalog;
import vn.edu.lucngan.service.TourLockService;

@Controller
public class BookingController {
    private static final String ROOT = "/dang-ky-tham-quan";
    private final BookingService bookings;
    private final ObjectProvider<CustomerAccountService> customers;
    private final ObjectProvider<TourLockService> locksProvider;
    private final ObjectProvider<TourCatalog> toursProvider;
    private final ObjectProvider<SeasonVisitService> seasonsProvider;

    public BookingController(BookingService bookings,
                             ObjectProvider<CustomerAccountService> customers,
                             ObjectProvider<TourLockService> locksProvider,
                             ObjectProvider<TourCatalog> toursProvider) {
        this(bookings, customers, locksProvider, toursProvider, null);
    }

    @Autowired
    public BookingController(BookingService bookings,
                             ObjectProvider<CustomerAccountService> customers,
                             ObjectProvider<TourLockService> locksProvider,
                             ObjectProvider<TourCatalog> toursProvider,
                             ObjectProvider<SeasonVisitService> seasonsProvider) {
        this.bookings = bookings;
        this.customers = customers;
        this.locksProvider = locksProvider;
        this.toursProvider = toursProvider;
        this.seasonsProvider = seasonsProvider;
    }

    @GetMapping(ROOT)
    public String form(@RequestParam(name = "tour", defaultValue = "") String tour,
                       @RequestParam(name = "diaDiem", defaultValue = "") String place,
                       @RequestParam(name = "ngay", defaultValue = "") String date,
                       @RequestParam(name = "soNguoi", defaultValue = "") String group,
                       @RequestParam(name = "ca", defaultValue = "") String slot,
                       Principal principal,
                       Model model) {
        if ((!tour.isEmpty() && !place.isEmpty()) || !validSlug(tour) || !validSlug(place)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var selected = !tour.isEmpty() ? "tour:" + tour : !place.isEmpty() ? "dia-diem:" + place : "";
        var choices = bookings.choices();
        SessionSlot chosenSlot = slot.isBlank() ? SessionSlot.MORNING : SessionSlot.fromValue(slot);
        String fullName = "";
        String phone = "";
        String email = "";
        String defaultNote = "";
        boolean prefilledFromAccount = false;

        var customerService = customers == null ? null : customers.getIfAvailable();
        if (principal != null && customerService != null) {
            var profile = customerService.findProfile(principal.getName()).orElse(null);
            if (profile != null) {
                fullName = profile.name();
                phone = profile.phone();
                email = profile.email();
                if (slot.isBlank() && profile.preferredSlot() != null) {
                    chosenSlot = profile.preferredSlot();
                }
                if (profile.defaultNote() != null && !profile.defaultNote().isBlank()) {
                    defaultNote = profile.defaultNote();
                }
                prefilledFromAccount = true;
            }
        }
        var request = new BookingForm(selected, fullName, phone, email,
                date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") ? date : bookings.today().toString(),
                prefillGroup(group, choices.suggestedGroup(selected)), defaultNote, UUID.randomUUID().toString(),
                chosenSlot.name());
        model.addAttribute("form", request);
        model.addAttribute("prefilledFromAccount", prefilledFromAccount);
        return render(model, request, choices);
    }

    @PostMapping(ROOT)
    public String submit(@Valid @ModelAttribute("form") BookingForm form, BindingResult errors,
                         Principal principal, Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                var customerService = customers == null ? null : customers.getIfAvailable();
                Long customerUserId = (principal != null && customerService != null)
                        ? customerService.resolveActiveUserId(principal.getName()).orElse(null)
                        : null;
                String reference = bookings.submit(form, customerUserId);
                redirect.addAttribute("ma", reference);
                return "redirect:" + ROOT + "/da-gui";
            } catch (BookingService.InvalidBooking exception) {
                errors.rejectValue(exception.field(), "booking.invalid", exception.getMessage());
            }
        }
        model.addAttribute("prefilledFromAccount", principal != null);
        return render(model, form, bookings.choices());
    }

    @GetMapping(ROOT + "/da-gui")
    public String receipt(@RequestParam(name = "ma", defaultValue = "") String reference, Model model) {
        if (!bookings.receiptExists(reference)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("reference", reference);
        model.addAttribute("receipt", bookings.receipt(reference).orElse(null));
        return "bookings/receipt";
    }

    @GetMapping(ROOT + "/tra-cuu")
    public String lookup(@RequestParam(name = "ma", defaultValue = "") String reference,
                         @RequestParam(name = "sdt", defaultValue = "") String phone,
                         Model model) {
        model.addAttribute("reference", reference.strip());
        model.addAttribute("phone", phone.strip());
        if (!reference.isBlank() || !phone.isBlank()) {
            try {
                var result = bookings.lookupPublic(reference, phone);
                model.addAttribute("searched", true);
                model.addAttribute("result", result.orElse(null));
            } catch (BookingService.InvalidBooking invalid) {
                model.addAttribute("searched", true);
                model.addAttribute("lookupError", invalid.getMessage());
            }
        } else {
            model.addAttribute("searched", false);
        }
        return "bookings/lookup";
    }

    private String render(Model model, BookingForm form, Booking.Choices choices) {
        var selected = bookings.selection(form.target());
        var locks = locksProvider == null ? null : locksProvider.getIfAvailable();
        var globalLock = locks != null ? locks.globalLock() : TourLockState.GlobalLock.unlocked();
        TourLockState.LockDecision selectedLock = TourLockState.LockDecision.open();
        var tourCatalog = toursProvider == null ? null : toursProvider.getIfAvailable();
        var seasonService = seasonsProvider == null ? null : seasonsProvider.getIfAvailable();
        if (locks != null && tourCatalog != null && form.target() != null && form.target().startsWith("tour:")) {
            String slug = form.target().substring("tour:".length()).strip();
            var tourOpt = tourCatalog.detail(slug);
            if (tourOpt.isPresent()) {
                selectedLock = locks.checkTourDisplayLock(tourOpt.get().tour().id());
            }
        }
        model.addAttribute("choices", choices);
        model.addAttribute("today", bookings.today());
        model.addAttribute("slots", SessionSlot.values());
        model.addAttribute("lycheeSchedule", seasonService != null ? seasonService.publishedSchedule().orElse(null) : null);
        model.addAttribute("globalLock", globalLock);
        model.addAttribute("selectedLock", selectedLock);
        model.addAttribute("unavailableTarget", form.target() != null && !choices.contains(form.target()));
        model.addAttribute("selectedSummary", selected == null ? null : selected.orElse(null));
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
            return Math.max(1, Math.min(50, Integer.parseInt(value)));
        } catch (NumberFormatException exception) {
            return suggested;
        }
    }
}
