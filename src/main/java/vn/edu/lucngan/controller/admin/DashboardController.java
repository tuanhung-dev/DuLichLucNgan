package vn.edu.lucngan.controller.admin;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.edu.lucngan.dto.ManagedTour;
import vn.edu.lucngan.dto.TourLockState;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.service.AdminAccountService;
import vn.edu.lucngan.service.BookingService;
import vn.edu.lucngan.service.DashboardService;
import vn.edu.lucngan.service.TourEditor;
import vn.edu.lucngan.service.TourLockService;

@Controller
public class DashboardController {
    private final DashboardService dashboard;
    private final AdminAccountRepository repository;
    private final AdminAccountService accounts;
    private final ObjectProvider<TourEditor> toursProvider;
    private final ObjectProvider<TourLockService> locksProvider;
    private final ObjectProvider<BookingService> bookingsProvider;

    public DashboardController(DashboardService dashboard, AdminAccountRepository repository, AdminAccountService accounts) {
        this(dashboard, repository, accounts, null, null, null);
    }

    @Autowired
    public DashboardController(DashboardService dashboard,
                               AdminAccountRepository repository,
                               AdminAccountService accounts,
                               ObjectProvider<TourEditor> toursProvider,
                               ObjectProvider<TourLockService> locksProvider,
                               ObjectProvider<BookingService> bookingsProvider) {
        this.dashboard = dashboard;
        this.repository = repository;
        this.accounts = accounts;
        this.toursProvider = toursProvider;
        this.locksProvider = locksProvider;
        this.bookingsProvider = bookingsProvider;
    }

    @GetMapping("/admin")
    public String show(Principal principal, Model model) {
        boolean ready = true;
        boolean databaseReady = repository.available();
        model.addAttribute("ready", ready);
        model.addAttribute("databaseReady", databaseReady);
        var staff = accounts.requireActiveStaff(principal.getName());
        model.addAttribute("dashboard", dashboard.load(staff.id()));

        var tourEditor = toursProvider == null ? null : toursProvider.getIfAvailable();
        var lockService = locksProvider == null ? null : locksProvider.getIfAvailable();
        var bookingService = bookingsProvider == null ? null : bookingsProvider.getIfAvailable();

        List<DashboardTourRow> tourRows = new ArrayList<>();
        int publishedToursCount = 0;
        int totalStopsCount = 0;
        if (tourEditor != null && tourEditor.available()) {
            Map<Integer, TourLockState.TourLock> activeLocks = lockService != null
                    ? lockService.activeTourLocksByTourId()
                    : Map.of();
            boolean globalLocked = lockService != null && lockService.globalLock().locked();
            for (ManagedTour t : tourEditor.allManaged()) {
                int stops = tourEditor.editingStops(t).size();
                totalStopsCount += stops;
                if (t.status() == PublicationStatus.PUBLISHED) {
                    publishedToursCount++;
                }
                boolean locked = globalLocked || activeLocks.containsKey(t.id());
                int bookingCount = bookingService != null ? bookingService.bookingsForTour(t.id()).size() : 0;
                tourRows.add(new DashboardTourRow(
                        t.id(),
                        t.slug(),
                        t.editingContent().title(),
                        t.editingContent().durationLabel(),
                        t.editingContent().groupLabel(),
                        t.editingContent().priceLabel() != null ? t.editingContent().priceLabel() : "Liên hệ",
                        t.editingContent().lycheeOnly(),
                        stops,
                        t.status().name(),
                        t.statusLabel(),
                        locked,
                        bookingCount
                ));
            }
        }
        model.addAttribute("tourRows", tourRows);
        model.addAttribute("publishedToursCount", publishedToursCount);
        model.addAttribute("totalStopsCount", totalStopsCount);
        return "admin/dashboard";
    }

    public record DashboardTourRow(
            int id,
            String slug,
            String title,
            String durationLabel,
            String groupLabel,
            String priceLabel,
            boolean lycheeOnly,
            int stopCount,
            String statusName,
            String statusLabel,
            boolean locked,
            int bookingCount
    ) {}
}
