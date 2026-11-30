package vn.edu.lucngan.controller.admin;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.service.AdminAccountService;
import vn.edu.lucngan.service.DashboardService;

@Controller
public class DashboardController {
    private final DashboardService dashboard;
    private final AdminAccountRepository repository;
    private final AdminAccountService accounts;

    public DashboardController(DashboardService dashboard, AdminAccountRepository repository, AdminAccountService accounts) {
        this.dashboard = dashboard;
        this.repository = repository;
        this.accounts = accounts;
    }

    @GetMapping("/admin")
    public String show(Principal principal, Model model) {
        boolean ready = true;
        boolean databaseReady = repository.available();
        model.addAttribute("ready", ready);
        model.addAttribute("databaseReady", databaseReady);
        var staff = accounts.requireActiveStaff(principal.getName());
        model.addAttribute("dashboard", dashboard.load(staff.id()));
        return "admin/dashboard";
    }
}
