package vn.edu.lucngan;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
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
import vn.edu.lucngan.service.TourDemo;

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
class TourPricingAndCustomerAccountTest {

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void resetState() {
        AdminAccountRepository.resetPreviewAccounts();
        CustomerAccountService.resetPreviewProfiles();
        CustomerAccountRepository.resetPreviewCustomers();
        TourDemo.reset();
        BookingService.resetDemoBookings();
    }

    private void registerTestCustomer() throws Exception {
        mvc.perform(post("/dang-ky")
                        .with(csrf())
                        .param("name", "Khách hàng mẫu")
                        .param("phone", "0912345678")
                        .param("email", "khachhang@lucngan.vn")
                        .param("password", "KhachHang123")
                        .param("confirmation", "KhachHang123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dang-nhap?registered"));
    }

    @Test
    void tourListPageRendersUnifiedPricingTableAndPolicyCards() throws Exception {
        mvc.perform(get("/tour"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("href=\"#bang-gia\"")))
                .andExpect(content().string(containsString("id=\"bang-gia\"")))
                .andExpect(content().string(containsString("Bảng giá chung các tour du lịch Lục Ngạn")))
                .andExpect(content().string(containsString("Giá ghép đoàn")))
                .andExpect(content().string(containsString("Nhóm riêng 3–4")))
                .andExpect(content().string(containsString("Nhóm riêng 1–2")))
                .andExpect(content().string(containsString("Trẻ em 5–10t")))
                .andExpect(content().string(containsString("Chính sách giá trẻ em")))
                .andExpect(content().string(containsString("Ghép đoàn linh hoạt")))
                .andExpect(content().string(containsString("Ưu đãi người cao tuổi")))
                .andExpect(content().string(containsString("Bảo hiểm &amp; Đổi hủy")))
                // Check adjusted prices in table
                .andExpect(content().string(containsString("180.000")))
                .andExpect(content().string(containsString("380.000")))
                .andExpect(content().string(containsString("280.000")))
                .andExpect(content().string(containsString("420.000")));
    }

    @Test
    void tourDetailPageRendersRichItineraryTierPricingAndServices() throws Exception {
        mvc.perform(get("/tour/mot-buoi-ghe-vuon-vai"))
                .andExpect(status().isOk())
                // Rich stops & timeline
                .andExpect(content().string(containsString("Check-in &amp; hái vải tươi tại Vườn vải sinh thái Lục Ngạn")))
                .andExpect(content().string(containsString("08:00 – 09:30")))
                .andExpect(content().string(containsString("Tìm hiểu quy trình thu hoạch &amp; đóng thùng lạnh xuất khẩu")))
                .andExpect(content().string(containsString("Thưởng thức trà vải hoa sen &amp; đặc sản chế biến")))
                // Tier pricing section
                .andExpect(content().string(containsString("id=\"bang-gia-tung-nguoi\"")))
                .andExpect(content().string(containsString("Bảng giá chi tiết từng người")))
                .andExpect(content().string(containsString("Đoàn ghép chuẩn")))
                .andExpect(content().string(containsString("Nhóm riêng 3–4 khách")))
                .andExpect(content().string(containsString("Nhóm riêng 1–2 khách")))
                .andExpect(content().string(containsString("Trẻ em dưới 5 tuổi")))
                .andExpect(content().string(containsString("Miễn phí (0 đ)")))
                .andExpect(content().string(containsString("Người cao tuổi")))
                // Included & excluded boxes
                .andExpect(content().string(containsString("Dịch vụ bao gồm")))
                .andExpect(content().string(containsString("Dịch vụ không bao gồm")))
                .andExpect(content().string(containsString("Vé vào cửa và phí tham quan")))
                .andExpect(content().string(containsString("Thưởng thức trái cây tươi ngon")));
    }

    @Test
    void fullDayTourShowsRichStopsAndFullDayFeatures() throws Exception {
        mvc.perform(get("/tour/mot-ngay-qua-ho-va-lang-nghe"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Du thuyền ngắm cảnh lòng hồ Khuôn Thần")))
                .andExpect(content().string(containsString("08:30 – 11:00")))
                .andExpect(content().string(containsString("Bữa trưa ẩm thực đồng quê ven hồ")))
                .andExpect(content().string(containsString("Trải nghiệm làng nghề mì Chũ Thủ Dương")))
                .andExpect(content().string(containsString("Dừng chân mua sắm sản phẩm OCOP Lục Ngạn")))
                .andExpect(content().string(containsString("380.000")));
    }

    @Test
    void customerAccountDashboardDisplaysSeededBookingsAndStats() throws Exception {
        registerTestCustomer();
        var loginResult = mvc.perform(formLogin("/dang-nhap")
                        .user("email", "khachhang@lucngan.vn")
                        .password("KhachHang123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tai-khoan"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        mvc.perform(get("/tai-khoan").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khách hàng mẫu")))
                .andExpect(content().string(containsString("khachhang@lucngan.vn")))
                .andExpect(content().string(containsString("Tổng đơn đã đặt")))
                .andExpect(content().string(containsString("Đang xử lý / đã duyệt")))
                .andExpect(content().string(containsString("Đã hoàn thành")))
                .andExpect(content().string(containsString("LN-B92F4A70E31C8D2140A1")))
                .andExpect(content().string(containsString("Một buổi ghé vườn vải")))
                .andExpect(content().string(containsString("LN-71C0A5F92D8B3410E592")))
                .andExpect(content().string(containsString("Hành trình cam bưởi &amp; Chùa cổ Am Vãi")))
                .andExpect(content().string(containsString("Hủy đơn này")));
    }

    @Test
    void customerCanUpdateProfileSettingsAndCancelBookingOnline() throws Exception {
        registerTestCustomer();
        var loginResult = mvc.perform(formLogin("/dang-nhap")
                        .user("email", "khachhang@lucngan.vn")
                        .password("KhachHang123"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        // Update profile
        mvc.perform(post("/tai-khoan/cai-dat")
                        .session(session)
                        .with(csrf())
                        .param("name", "Khách hàng VIP Lục Ngạn")
                        .param("phone", "0988776655")
                        .param("preferredSlot", "AFTERNOON")
                        .param("defaultNote", "Cần chuẩn bị ô che nắng và đón tại bến xe Chũ"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tai-khoan"));

        // Verify updated profile reflected on /tai-khoan
        mvc.perform(get("/tai-khoan").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khách hàng VIP Lục Ngạn")))
                .andExpect(content().string(containsString("0988776655")))
                .andExpect(content().string(containsString("Cần chuẩn bị ô che nắng và đón tại bến xe Chũ")))
                .andExpect(content().string(containsString("id=\"cai-dat-tai-khoan\"")))
                .andExpect(content().string(containsString("account-autofill-preview")))
                .andExpect(content().string(containsString("data-slot-pick=\"AFTERNOON\"")))
                .andExpect(content().string(containsString("id=\"account-pw-strength\"")));

        // Cancel booking id 1
        mvc.perform(post("/tai-khoan/don-tour/1/huy")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tai-khoan"));

        // Verify booking status is updated to cancelled
        mvc.perform(get("/tai-khoan").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Đã hủy")));
    }
}
