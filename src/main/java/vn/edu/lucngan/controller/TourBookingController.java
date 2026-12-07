package vn.edu.lucngan.controller;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Optional;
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
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.dto.TourLockState;
import vn.edu.lucngan.entity.SessionSlot;
import vn.edu.lucngan.service.BookingService;
import vn.edu.lucngan.service.CustomerAccountService;
import vn.edu.lucngan.service.SeasonVisitService;
import vn.edu.lucngan.service.TourAvailability;
import vn.edu.lucngan.service.TourCatalog;
import vn.edu.lucngan.service.TourLockService;

@Controller
public class TourBookingController {
    private final BookingService bookings;
    private final ObjectProvider<CustomerAccountService> customersProvider;
    private final ObjectProvider<TourLockService> locksProvider;
    private final ObjectProvider<TourCatalog> toursProvider;
    private final ObjectProvider<SeasonVisitService> seasonsProvider;

    public TourBookingController(BookingService bookings,
                                 ObjectProvider<CustomerAccountService> customersProvider,
                                 ObjectProvider<TourLockService> locksProvider,
                                 ObjectProvider<TourCatalog> toursProvider) {
        this(bookings, customersProvider, locksProvider, toursProvider, null);
    }

    @Autowired
    public TourBookingController(BookingService bookings,
                                 ObjectProvider<CustomerAccountService> customersProvider,
                                 ObjectProvider<TourLockService> locksProvider,
                                 ObjectProvider<TourCatalog> toursProvider,
                                 ObjectProvider<SeasonVisitService> seasonsProvider) {
        this.bookings = bookings;
        this.customersProvider = customersProvider;
        this.locksProvider = locksProvider;
        this.toursProvider = toursProvider;
        this.seasonsProvider = seasonsProvider;
    }

    @GetMapping("/dat-tour")
    public String bookPage(@RequestParam(name = "tour", defaultValue = "") String tour,
                           @RequestParam(name = "ngay", defaultValue = "") String date,
                           @RequestParam(name = "ca", defaultValue = "") String slot,
                           @RequestParam(name = "soNguoi", defaultValue = "") String group,
                           Principal principal,
                           Model model) {
        if (!validSlug(tour)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var choices = bookings.choices();
        String selected = !tour.isEmpty() ? "tour:" + tour : "";
        String fullName = "";
        String phone = "";
        String email = "";
        String defaultNote = "";
        SessionSlot chosenSlot = slot.isBlank() ? SessionSlot.MORNING : SessionSlot.fromValue(slot);
        boolean prefilledFromAccount = false;

        var customers = customersProvider.getIfAvailable();
        if (principal != null && customers != null) {
            var profile = customers.findProfile(principal.getName()).orElse(null);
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
            } else if (principal.getName().contains("@")) {
                email = principal.getName();
            }
        }

        int suggestedGroup = !selected.isEmpty() ? choices.suggestedGroup(selected) : 2;
        var form = new BookingForm(
                selected,
                fullName,
                phone,
                email,
                date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") ? date : bookings.today().toString(),
                prefillGroup(group, suggestedGroup),
                defaultNote,
                UUID.randomUUID().toString(),
                chosenSlot.name()
        );
        model.addAttribute("form", form);
        model.addAttribute("prefilledFromAccount", prefilledFromAccount);
        return render(model, form, choices);
    }

    @PostMapping("/dat-tour")
    public String submitTourBooking(@Valid @ModelAttribute("form") BookingForm form,
                                    BindingResult errors,
                                    Principal principal,
                                    Model model,
                                    RedirectAttributes redirect) {
        if (form.target() == null || !form.target().startsWith("tour:")) {
            errors.rejectValue("target", "booking.target", "Vui lòng chọn một tour du lịch Lục Ngạn.");
        }
        if (!errors.hasErrors()) {
            try {
                Long customerUserId = resolveCustomerUserId(principal);
                String reference = bookings.submit(form, customerUserId);
                redirect.addAttribute("ma", reference);
                return "redirect:/dang-ky-tham-quan/da-gui";
            } catch (BookingService.InvalidBooking exception) {
                errors.rejectValue(exception.field(), "booking." + exception.field(), exception.getMessage());
            }
        }
        model.addAttribute("prefilledFromAccount", principal != null);
        return render(model, form, bookings.choices());
    }

    private Long resolveCustomerUserId(Principal principal) {
        if (principal == null) {
            return null;
        }
        var customers = customersProvider.getIfAvailable();
        return customers == null ? null : customers.resolveActiveUserId(principal.getName()).orElse(null);
    }

    private String render(Model model, BookingForm form, Booking.Choices choices) {
        var selected = bookings.selection(form.target());
        var locks = locksProvider == null ? null : locksProvider.getIfAvailable();
        var globalLock = locks != null ? locks.globalLock() : TourLockState.GlobalLock.unlocked();
        TourLockState.LockDecision selectedLock = TourLockState.LockDecision.open();
        var tourCatalog = toursProvider == null ? null : toursProvider.getIfAvailable();
        var seasonService = seasonsProvider == null ? null : seasonsProvider.getIfAvailable();
        Optional<SeasonSchedule> lycheeSchedule = seasonService != null ? seasonService.publishedSchedule() : Optional.empty();

        java.util.List<TourPickerCard> tourCards = new java.util.ArrayList<>();
        if (tourCatalog != null) {
            var activeTourLocks = locks != null ? locks.activeTourLocksByTourId() : java.util.Map.<Integer, TourLockState.TourLock>of();
            for (var tour : tourCatalog.publishedTours()) {
                var info = tour.content();
                var cover = tour.cover();
                String img = (cover != null && cover.publicPath(tour.slug()) != null)
                        ? cover.publicPath(tour.slug())
                        : "/images/tour-vuon-vai.webp";
                var lock = activeTourLocks.get(tour.id());
                boolean locked = globalLock.locked() || lock != null;
                String lockMsg = globalLock.locked() ? globalLock.effectiveReason()
                        : (lock != null ? lock.displayReason() : "");
                var availStatus = TourAvailability.status(tour, info.lycheeOnly() ? lycheeSchedule : Optional.empty());
                boolean bookable = choices.contains("tour:" + tour.slug()) && !locked;
                String unavailableReason = locked ? lockMsg : (!availStatus.planningAvailable() ? availStatus.label() : "");
                tourCards.add(new TourPickerCard(
                        "tour:" + tour.slug(),
                        tour.slug(),
                        info.title(),
                        info.summary(),
                        info.durationLabel(),
                        info.groupLabel(),
                        info.minGroup(),
                        info.maxGroup() != null ? info.maxGroup() : 50,
                        info.priceLabel(),
                        info.price() != null ? info.price().toPlainString() : "0",
                        info.priceUnit() != null ? info.priceUnit() : "khách",
                        img,
                        info.lycheeOnly(),
                        locked,
                        unavailableReason,
                        bookable,
                        "/tour/" + tour.slug()));
            }
        }
        if (locks != null && tourCatalog != null && form.target() != null && form.target().startsWith("tour:")) {
            String slug = form.target().substring("tour:".length()).strip();
            var tourOpt = tourCatalog.detail(slug);
            if (tourOpt.isPresent()) {
                selectedLock = locks.checkTourDisplayLock(tourOpt.get().tour().id());
            }
        }
        model.addAttribute("choices", choices);
        model.addAttribute("tours", choices.tours());
        model.addAttribute("tourCards", tourCards);
        model.addAttribute("slots", SessionSlot.values());
        model.addAttribute("today", bookings.today());
        model.addAttribute("lycheeSchedule", lycheeSchedule.orElse(null));
        model.addAttribute("autoApproveMinGroup", Tour.Content.AUTO_APPROVE_MIN_GROUP);
        model.addAttribute("globalLock", globalLock);
        model.addAttribute("selectedLock", selectedLock);
        model.addAttribute("unavailableTarget", form.target() != null && !form.target().isEmpty() && !choices.contains(form.target()));
        model.addAttribute("selectedSummary", selected == null ? null : selected.orElse(null));
        return "tours/book";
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

    public record TourPickerCard(
            String targetValue,
            String slug,
            String title,
            String summary,
            String durationLabel,
            String groupLabel,
            int minGroup,
            int maxGroup,
            String priceLabel,
            String rawPrice,
            String priceUnit,
            String imagePath,
            boolean lycheeOnly,
            boolean locked,
            String lockReason,
            boolean bookable,
            String detailPath
    ) {}
}
