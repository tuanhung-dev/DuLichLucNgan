package vn.edu.lucngan.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.Booking;
import vn.edu.lucngan.dto.CustomerProfile;
import vn.edu.lucngan.dto.CustomerProfileForm;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.entity.SessionSlot;
import vn.edu.lucngan.service.BookingService;
import vn.edu.lucngan.service.CustomerAccountService;
import vn.edu.lucngan.service.TourCatalog;

@Controller
@RequestMapping("/tai-khoan")
public class CustomerAccountController {
    private final CustomerAccountService customers;
    private final BookingService bookings;
    private final ObjectProvider<TourCatalog> toursProvider;

    public CustomerAccountController(CustomerAccountService customers, BookingService bookings) {
        this(customers, bookings, null);
    }

    @Autowired
    public CustomerAccountController(CustomerAccountService customers,
                                     BookingService bookings,
                                     ObjectProvider<TourCatalog> toursProvider) {
        this.customers = customers;
        this.bookings = bookings;
        this.toursProvider = toursProvider;
    }

    @GetMapping
    public String myBookings(Principal principal, Model model) {
        CustomerProfile profile = customers.findProfile(principal.getName()).orElse(null);
        List<Booking.CustomerBookingView> items = profile != null
                ? bookings.findForCustomer(profile.id())
                : List.of();
        long activeCount = items.stream()
                .filter(b -> !b.archived() && b.status() != BookingStatus.CANCELLED && b.status() != BookingStatus.COMPLETED)
                .count();
        long completedCount = items.stream()
                .filter(b -> b.status() == BookingStatus.COMPLETED)
                .count();
        long cancelledCount = items.stream()
                .filter(b -> b.status() == BookingStatus.CANCELLED)
                .count();
        var tourCatalog = toursProvider == null ? null : toursProvider.getIfAvailable();
        Map<Integer, String> tourSlugs = tourCatalog != null
                ? tourCatalog.publishedTours().stream().collect(Collectors.toMap(Tour::id, Tour::slug, (a, b) -> a))
                : Map.of();

        model.addAttribute("profile", profile);
        model.addAttribute("accountEmail", principal.getName());
        model.addAttribute("bookings", items);
        model.addAttribute("activeCount", activeCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("cancelledCount", cancelledCount);
        model.addAttribute("tourSlugs", tourSlugs);
        model.addAttribute("slots", SessionSlot.values());
        model.addAttribute("today", bookings.today());
        return "account/bookings";
    }

    @PostMapping("/don-tour/{id}/huy")
    public String cancelBooking(@PathVariable("id") long id,
                                Principal principal,
                                RedirectAttributes flash) {
        try {
            long userId = customers.resolveActiveUserId(principal.getName())
                    .orElseThrow(() -> new AccessDeniedException("Không tìm thấy tài khoản đang hoạt động."));
            String reference = bookings.cancelByCustomer(id, userId, principal.getName());
            flash.addFlashAttribute("success", "Đã hủy đơn " + reference + " thành công.");
        } catch (IllegalArgumentException | IllegalStateException | OptimisticLockingFailureException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/tai-khoan";
    }

    @PostMapping("/cai-dat")
    public String updateProfile(@RequestParam("name") String name,
                                @RequestParam(name = "phone", defaultValue = "") String phone,
                                @RequestParam(name = "preferredSlot", defaultValue = "MORNING") String preferredSlot,
                                @RequestParam(name = "defaultNote", defaultValue = "") String defaultNote,
                                Principal principal,
                                RedirectAttributes flash) {
        try {
            customers.updateProfile(principal.getName(),
                    new CustomerProfileForm(name, phone, SessionSlot.fromValue(preferredSlot), false, defaultNote));
            flash.addFlashAttribute("success", "Đã cập nhật thông tin tài khoản và tùy chọn đặt tour.");
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/tai-khoan";
    }

    @PostMapping("/mat-khau")
    public String changePassword(@RequestParam("currentPassword") String currentPassword,
                                 @RequestParam("nextPassword") String nextPassword,
                                 @RequestParam("confirmation") String confirmation,
                                 Principal principal,
                                 Authentication authentication,
                                 HttpServletRequest request,
                                 HttpServletResponse response,
                                 RedirectAttributes flash) {
        try {
            customers.changePassword(principal.getName(), currentPassword, nextPassword, confirmation);
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
            return "redirect:/tai-khoan";
        }
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return "redirect:/dang-nhap?changed";
    }
}
