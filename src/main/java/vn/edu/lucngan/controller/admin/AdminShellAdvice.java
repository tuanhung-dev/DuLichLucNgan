package vn.edu.lucngan.controller.admin;

import java.security.Principal;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import vn.edu.lucngan.service.TourLockService;

@ControllerAdvice(basePackages = "vn.edu.lucngan.controller.admin")
public class AdminShellAdvice {
    private final ObjectProvider<TourLockService> tourLocksProvider;

    @Autowired
    public AdminShellAdvice(ObjectProvider<TourLockService> tourLocksProvider) {
        this.tourLocksProvider = tourLocksProvider;
    }

    @ModelAttribute
    public void populateAdminRoleContext(Authentication authentication, Principal principal, Model model) {
        boolean isAdmin = false;
        boolean isOperator = false;
        if (authentication != null) {
            isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(auth -> "ROLE_ADMIN".equals(auth.getAuthority()));
            isOperator = !isAdmin && authentication.getAuthorities().stream()
                    .anyMatch(auth -> "ROLE_OPERATOR".equals(auth.getAuthority()));
        }
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("isOperator", isOperator);
        model.addAttribute("isStaff", isAdmin || isOperator);
        model.addAttribute("currentStaffEmail", principal == null ? "" : principal.getName());
        model.addAttribute("currentStaffRoleLabel", isAdmin ? "Admin điều hành" : isOperator ? "Quản trị viên" : "");

        var locks = tourLocksProvider == null ? null : tourLocksProvider.getIfAvailable();
        boolean globalLocked = false;
        String globalLockReason = "";
        if (locks != null) {
            try {
                var gl = locks.globalLock();
                globalLocked = gl.locked();
                globalLockReason = gl.effectiveReason();
            } catch (RuntimeException ignored) {
                // Keep admin header resilient.
            }
        }
        model.addAttribute("navGlobalBookingLocked", globalLocked);
        model.addAttribute("navGlobalLockReason", globalLockReason);
    }
}
