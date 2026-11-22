package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import vn.edu.lucngan.dto.AccountForm;
import vn.edu.lucngan.dto.ContactInfo;
import vn.edu.lucngan.dto.ContactMessage;
import vn.edu.lucngan.dto.ManagedAccount;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.entity.BookingStatus;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.repository.ContactRepository;
import vn.edu.lucngan.repository.DashboardRepository;
import vn.edu.lucngan.repository.SiteContentDraftRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminWorkspaceTest {
    private static final String ADMIN = "admin@example.org";

    @Test
    void dashboardUsesCurrentCountsAndActualContentTables() {
        var repo = mock(DashboardRepository.class);
        var dates = mock(SeasonVisitService.class);
        var date = LocalDate.of(2027, 6, 12);
        when(dates.today()).thenReturn(date);
        when(repo.exists("dbo.Bookings")).thenReturn(true);
        when(repo.exists("dbo.ContactMessages")).thenReturn(true);
        when(repo.exists("dbo.Destinations")).thenReturn(true);
        when(repo.countContent(DashboardService.Module.DESTINATIONS)).thenReturn(7);
        when(repo.newMessages()).thenReturn(3);
        when(repo.bookingCounts(date)).thenReturn(
                new DashboardRepository.BookingCounts(Map.of(BookingStatus.PENDING, 4), 2, 1, 0),
                new DashboardRepository.BookingCounts(Map.of(BookingStatus.PENDING, 3, BookingStatus.CONFIRMED, 1), 2, 0, 1));
        var dashboard = new DashboardService(repo, dates);

        var first = dashboard.load();
        assertThat(first.pendingBookings()).isEqualTo(4);
        assertThat(first.overduePending()).isEqualTo(1);
        assertThat(first.today()).isEqualTo(date);
        assertThat(first.totalBookings()).isEqualTo(6);
        assertThat(first.newMessages()).isEqualTo(3);
        assertThat(first.catalog()).extracting(DashboardService.Metric::label).containsExactly("Địa điểm");
        var after = dashboard.load();
        assertThat(after.pendingBookings()).isEqualTo(3);
        assertThat(after.confirmedToday()).isEqualTo(1);
        assertThat(after.totalBookings()).isEqualTo(6);
    }

    @Test
    void preservesLastActiveAdminAndExpiresSessionsAfterRoleChange() {
        var repo = mock(AdminAccountRepository.class);
        var encoder = mock(PasswordEncoder.class);
        var accounts = new AdminAccountService(repo, encoder);
        var admin = new ManagedAccount(1, ADMIN, "Admin", ManagedAccount.Role.ADMIN, true, 0);
        var demote = new AccountForm("Admin", ADMIN, ManagedAccount.Role.USER, true);
        when(repo.lockActiveAdmins()).thenReturn(List.of(1L));
        when(repo.activeAdminId(ADMIN)).thenReturn(Optional.of(1L));
        when(repo.managed(1)).thenReturn(Optional.of(admin));
        var service = new AccountManagementService(repo, accounts, encoder);

        assertThatThrownBy(() -> service.update(1, 0, demote, ADMIN))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("ít nhất một");
        verify(repo, never()).update(any(), any(), anyBoolean());

        when(repo.lockActiveAdmins()).thenReturn(List.of(1L, 2L));
        when(repo.update(admin, demote, true)).thenReturn(1);
        service.update(1, 0, demote, ADMIN);
        verify(repo).update(admin, demote, true);
    }

    @Test
    void separatesMessageSourcesAndValidatesSocialLinks() {
        var repo = mock(ContactRepository.class);
        var site = mock(SiteContentService.class);
        var editor = mock(SiteContentDraftRepository.class);
        var users = mock(AdminAccountRepository.class);
        when(users.activeAdminId(ADMIN)).thenReturn(Optional.of(9L));
        when(site.findPublished(anyCollection())).thenReturn(Map.of(
                "CONTACT_ZALO", new PageContent("Zalo", "https://zalo.me/kinh-doanh"),
                "CONTACT_FACEBOOK", new PageContent("Facebook", "https://facebook.com.example.org/dulieu")));
        var service = new ContactService(repo, site, editor, new AdminAccountService(users, mock(PasswordEncoder.class)));
        assertThat(service.info().zalo()).isEqualTo("https://zalo.me/kinh-doanh");
        assertThat(service.info().facebook()).isEmpty();
        assertThatThrownBy(() -> service.saveInfo(new ContactInfo("", "", "", "http://facebook.com/test", ""), ADMIN))
                .isInstanceOf(ContactService.InvalidField.class);
        verify(editor, never()).publish(any(), any());

        service.process(4, ADMIN, ContactMessage.Source.SEASON);
        verify(repo).process(4, 9, ContactMessage.Source.SEASON);
        service.archive(5, ADMIN, null);
        verify(repo).archive(5, 9, null);
    }
}
