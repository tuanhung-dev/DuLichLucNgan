package vn.edu.lucngan.controller.admin;

import java.security.Principal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.service.TourLockService;

@Controller
@RequestMapping("/admin/khoa-tour")
public class TourLockAdminController {
    private static final String ROOT = "redirect:/admin/khoa-tour";
    private final TourLockService locks;

    public TourLockAdminController(TourLockService locks) {
        this.locks = locks;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("active", "tour-locks");
        model.addAttribute("dbReady", locks.available());
        model.addAttribute("globalLock", locks.globalLock());
        model.addAttribute("tourLocks", locks.allManagedTourLocks());
        return "admin/locks/index";
    }

    @PostMapping("/he-thong")
    public String saveGlobal(@RequestParam(name = "globalLocked", defaultValue = "false") boolean globalLocked,
                             @RequestParam(name = "reason", defaultValue = "") String reason,
                             Principal principal,
                             RedirectAttributes flash) {
        try {
            locks.updateGlobalSettings(globalLocked, reason, principal.getName());
            flash.addFlashAttribute("notice", globalLocked
                    ? "Đã khóa đặt tour toàn hệ thống."
                    : "Đã mở lại đặt tour toàn hệ thống.");
        } catch (AccessDeniedException denied) {
            throw denied;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return ROOT;
    }

    @PostMapping("/tour/{tourId}")
    public String saveTourLock(@PathVariable("tourId") int tourId,
                               @RequestParam("locked") boolean locked,
                               @RequestParam(name = "reason", defaultValue = "") String reason,
                               Principal principal,
                               RedirectAttributes flash) {
        try {
            locks.updateTourLock(tourId, locked, reason, principal.getName());
            flash.addFlashAttribute("notice", locked
                    ? "Đã khóa nhận đặt tour."
                    : "Đã mở lại nhận đặt tour.");
        } catch (AccessDeniedException denied) {
            throw denied;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return ROOT;
    }
}
