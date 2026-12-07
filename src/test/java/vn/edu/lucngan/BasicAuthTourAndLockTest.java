package vn.edu.lucngan;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import vn.edu.lucngan.repository.AdminAccountRepository;
import vn.edu.lucngan.repository.CustomerAccountRepository;
import vn.edu.lucngan.service.BookingService;
import vn.edu.lucngan.service.CustomerAccountService;
import vn.edu.lucngan.service.TourLockService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BasicAuthTourAndLockTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private AdminAccountRepository accountRepository;

    @BeforeEach
    void resetDemoState() {
        AdminAccountRepository.resetPreviewAccounts();
        CustomerAccountService.resetPreviewProfiles();
        CustomerAccountRepository.resetPreviewCustomers();
        TourLockService.resetDemoLocks();
        BookingService.resetDemoBookings();
    }

    private void registerCustomer(String name, String phone, String email, String password) throws Exception {
        mvc.perform(post("/dang-ky")
                        .with(csrf())
                        .param("name", name)
                        .param("phone", phone)
                        .param("email", email)
                        .param("password", password)
                        .param("confirmation", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dang-nhap?registered"));
    }

    @Test
    void loginPageAndRegisterWorkInBasicModeWithoutDemoAccountShortcuts() throws Exception {
        mvc.perform(get("/dang-nhap"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"login-email\"")))
                .andExpect(content().string(containsString("id=\"login-password\"")))
                .andExpect(content().string(not(containsString("id=\"quick-login-customer-btn\""))))
                .andExpect(content().string(not(containsString("id=\"quick-login-admin-btn\""))))
                .andExpect(content().string(not(containsString("auth-demo-shortcuts"))))
                .andExpect(content().string(containsString("href=\"/dang-ky\"")));

        mvc.perform(get("/dang-ky"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"reg-name\"")))
                .andExpect(content().string(not(containsString("id=\"fill-demo-register-btn\""))))
                .andExpect(content().string(not(containsString("auth-demo-shortcuts"))));

        String uniqueEmail = "user" + System.nanoTime() + "@example.com";
        registerCustomer("Nguyễn Văn Cơ Bản", "0912345678", uniqueEmail, "123456");

        mvc.perform(formLogin("/dang-nhap").user("email", uniqueEmail).password("123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tai-khoan"));
    }

    @Test
    void onlySingleAdminAndRegisteredCustomerCanLogin() throws Exception {
        // Hệ thống khởi tạo chỉ có duy nhất 1 tài khoản Admin
        assertThat(accountRepository.managed())
                .hasSize(1)
                .extracting(acc -> acc.email())
                .containsExactly("admin@lucngan.vn");

        // Tài khoản khách hàng chưa đăng ký không thể đăng nhập
        mvc.perform(formLogin("/dang-nhap").user("email", "khachhang@lucngan.vn").password("KhachHang123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dang-nhap?error"));

        // Sau khi đăng ký tài khoản khách hàng mới có thể đăng nhập
        registerCustomer("Khách hàng đã đăng ký", "0912345678", "khachhang@lucngan.vn", "KhachHang123");

        mvc.perform(formLogin("/dang-nhap").user("email", "khachhang@lucngan.vn").password("KhachHang123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tai-khoan"));

        // Tài khoản Admin duy nhất đăng nhập thành công
        mvc.perform(formLogin("/dang-nhap").user("email", "admin@lucngan.vn").password("Admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));

        mvc.perform(formLogin("/admin/login").user("email", "admin@lucngan.vn").password("Admin123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin"));
    }

    @Test
    void customerBooksTourViewsReceiptLooksUpAndCancelsAndAdminSeesIt() throws Exception {
        registerCustomer("Khách hàng mẫu", "0912345678", "khachhang@lucngan.vn", "KhachHang123");
        var loginResult = mvc.perform(formLogin("/dang-nhap")
                        .user("email", "khachhang@lucngan.vn")
                        .password("KhachHang123"))
                .andReturn();
        MockHttpSession customerSession = (MockHttpSession) loginResult.getRequest().getSession(false);

        String visitDate = LocalDate.now().plusDays(3).toString();
        var submitResult = mvc.perform(post("/dat-tour")
                        .session(customerSession)
                        .with(csrf())
                        .param("target", "tour:mot-ngay-qua-ho-va-lang-nghe")
                        .param("fullName", "Khách hàng mẫu")
                        .param("phone", "0912345678")
                        .param("email", "khachhang@lucngan.vn")
                        .param("visitDate", visitDate)
                        .param("sessionSlot", "MORNING")
                        .param("groupSize", "3")
                        .param("token", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String redirectLocation = submitResult.getResponse().getRedirectedUrl();
        String ref = redirectLocation.substring(redirectLocation.indexOf("ma=") + 3);

        mvc.perform(get("/dang-ky-tham-quan/da-gui").param("ma", ref))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(ref)))
                .andExpect(content().string(containsString("Một ngày qua hồ và làng nghề")));

        mvc.perform(get("/dang-ky-tham-quan/tra-cuu").param("ma", ref).param("sdt", "0912345678"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(ref)))
                .andExpect(content().string(containsString("Chờ xác nhận")));

        mvc.perform(get("/tai-khoan").session(customerSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(ref)))
                .andExpect(content().string(containsString("Hủy đơn này")));

        var adminLogin = mvc.perform(formLogin("/admin/login").user("email", "admin@lucngan.vn").password("Admin123"))
                .andReturn();
        MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession(false);

        mvc.perform(get("/admin/dang-ky-tham-quan").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(ref)));
    }

    @Test
    @WithMockUser(username = "admin@lucngan.vn", roles = "ADMIN")
    void basicTourLockingBlocksAndUnblocksTourBooking() throws Exception {
        mvc.perform(get("/admin/khoa-tour"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Quản lý Khóa tour")));

        // Lock single tour id 2 (mot-ngay-qua-ho-va-lang-nghe)
        mvc.perform(post("/admin/khoa-tour/tour/2")
                        .with(csrf())
                        .param("locked", "true")
                        .param("reason", "Đang bảo trì bến thuyền"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/khoa-tour"));

        mvc.perform(get("/tour/mot-ngay-qua-ho-va-lang-nghe"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đang bảo trì bến thuyền")))
                .andExpect(content().string(not(containsString("Đặt tour này ngay"))));

        mvc.perform(post("/dat-tour")
                        .with(csrf())
                        .param("target", "tour:mot-ngay-qua-ho-va-lang-nghe")
                        .param("fullName", "Trần Văn A")
                        .param("phone", "0912345678")
                        .param("visitDate", LocalDate.now().plusDays(2).toString())
                        .param("sessionSlot", "MORNING")
                        .param("groupSize", "2")
                        .param("token", UUID.randomUUID().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đang bảo trì bến thuyền")));

        // Unlock tour id 2
        mvc.perform(post("/admin/khoa-tour/tour/2")
                        .with(csrf())
                        .param("locked", "false"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get("/tour/mot-ngay-qua-ho-va-lang-nghe"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đặt tour này ngay")));
    }

    @Test
    void upgradedLoginRegisterAccountPreferencesAndBookingStudioWorkTogether() throws Exception {
        for (String formPath : new String[]{"/dang-nhap", "/dang-ky", "/dat-tour", "/dang-ky-tham-quan"}) {
            var res = mvc.perform(get(formPath))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("name=\"_csrf\"")))
                    .andReturn();
            org.assertj.core.api.Assertions.assertThat(res.getRequest().getSession(false))
                    .as("Session should be eagerly initialized for CSRF on %s", formPath)
                    .isNotNull();
        }

        mvc.perform(get("/dang-nhap").param("sessionExpired", "").param("next", "/dat-tour"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Phiên đăng nhập đã hết hạn")))
                .andExpect(content().string(containsString("quay lại trang đặt tour")));

        // Field-level registration validation
        mvc.perform(post("/dang-ky")
                        .with(csrf())
                        .param("name", "Khách Test")
                        .param("phone", "0912345678")
                        .param("email", "khachhang@lucngan.vn")
                        .param("password", "123456")
                        .param("confirmation", "654321"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Xác nhận mật khẩu chưa khớp.")));

        registerCustomer("Khách hàng mẫu", "0912345678", "khachhang@lucngan.vn", "KhachHang123");

        var loginResult = mvc.perform(formLogin("/dang-nhap")
                        .user("email", "khachhang@lucngan.vn")
                        .password("KhachHang123"))
                .andExpect(redirectedUrl("/tai-khoan"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        // Save preferred slot & default note in customer profile
        mvc.perform(post("/tai-khoan/cai-dat")
                        .session(session)
                        .with(csrf())
                        .param("name", "Khách hàng mẫu")
                        .param("phone", "0912345678")
                        .param("preferredSlot", "AFTERNOON")
                        .param("defaultNote", "Đón tại ngã tư Chũ"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tai-khoan"));

        // Booking studio should pre-fill preferred slot & default note and render live receipt & stepper
        mvc.perform(get("/dat-tour").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"booking-stepper\"")))
                .andExpect(content().string(containsString("id=\"live-receipt-card\"")))
                .andExpect(content().string(containsString("data-slot-pill=\"AFTERNOON\"")))
                .andExpect(content().string(containsString("<option value=\"AFTERNOON\" selected=\"selected\">")))
                .andExpect(content().string(containsString("Đ&oacute;n tại ng&atilde; tư Chũ")));

        // Submit and verify upgraded receipt page
        var submitResult = mvc.perform(post("/dat-tour")
                        .session(session)
                        .with(csrf())
                        .param("target", "tour:mot-ngay-qua-ho-va-lang-nghe")
                        .param("fullName", "Khách hàng mẫu")
                        .param("phone", "0912345678")
                        .param("email", "khachhang@lucngan.vn")
                        .param("visitDate", LocalDate.now().plusDays(4).toString())
                        .param("sessionSlot", "AFTERNOON")
                        .param("groupSize", "5")
                        .param("note", "Đón tại ngã tư Chũ")
                        .param("token", UUID.randomUUID().toString()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        String redirectLocation = submitResult.getResponse().getRedirectedUrl();
        String ref = redirectLocation.substring(redirectLocation.indexOf("ma=") + 3);

        mvc.perform(get("/dang-ky-tham-quan/da-gui").param("ma", ref))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-copy-code=\"" + ref + "\"")))
                .andExpect(content().string(containsString("ticket-timeline")));

        mvc.perform(get("/tai-khoan").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("account-filter-tabs")))
                .andExpect(content().string(containsString("data-copy-code=\"" + ref + "\"")));
    }
}
