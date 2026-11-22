package vn.edu.lucngan;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import vn.edu.lucngan.dto.BookingForm;
import vn.edu.lucngan.service.BookingService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("preview")
class BookingWebFlowTest {
    private static final String CODE = "LN-ABCDEF0123456789ABCD";
    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private BookingService bookings;

    @Test
    void successfulPostRedirectsToReceiptWithoutContactInformation() throws Exception {
        when(bookings.available()).thenReturn(true);
        when(bookings.submit(any())).thenReturn(CODE);
        when(bookings.receiptExists(CODE)).thenReturn(true);
        String token = UUID.randomUUID().toString();
        mvc.perform(post("/dang-ky-tham-quan").with(csrf())
                        .param("target", "tour:mot-ngay-qua-ho-va-lang-nghe")
                        .param("fullName", "Người thử A").param("phone", "0900000012")
                        .param("email", "visitor@example.org").param("visitDate", "2027-06-12")
                        .param("groupSize", "3").param("note", "Ghi chú nội bộ").param("token", token))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dang-ky-tham-quan/da-gui?ma=" + CODE));
        verify(bookings).submit(new BookingForm("tour:mot-ngay-qua-ho-va-lang-nghe", "Người thử A", "0900000012",
                "visitor@example.org", "2027-06-12", 3, "Ghi chú nội bộ", token));

        mvc.perform(get("/dang-ky-tham-quan/da-gui").param("ma", CODE))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(CODE)))
                .andExpect(content().string(not(containsString("0900000012"))))
                .andExpect(content().string(not(containsString("visitor@example.org"))));
    }

    @Test
    void publicFormRequiresCsrf() throws Exception {
        mvc.perform(post("/dang-ky-tham-quan")).andExpect(status().isForbidden());
    }
}
