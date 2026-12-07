package vn.edu.lucngan;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import vn.edu.lucngan.dto.FieldHubForm;
import vn.edu.lucngan.dto.SpecialtyTopicForm;
import vn.edu.lucngan.dto.TourForm;
import vn.edu.lucngan.dto.TourStopForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.service.DestinationEditor;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.FieldHubCatalog;
import vn.edu.lucngan.service.SpecialtyDemo;
import vn.edu.lucngan.service.SpecialtyTopicCatalog;
import vn.edu.lucngan.service.TourEditor;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminClientDataSyncTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private SpecialtyTopicCatalog specialtyTopics;

    @Autowired
    private FieldHubCatalog fieldHubs;

    @Autowired
    private TourEditor tourEditor;

    @AfterEach
    void tearDown() {
        TourEditor.resetDemoTours();
        DestinationEditor.resetDemoDestinations();
        SpecialtyDemo.reset();
        SpecialtyTopicCatalog.reset();
        FieldHubCatalog.reset();
        EditorialService.reset();
    }

    @Test
    void topicAdminSyncsWithPublicTopicPages() throws Exception {
        var original = specialtyTopics.findPublished("lich-dac-san-bon-mua").orElseThrow();
        var form = new SpecialtyTopicForm(
                "Chuyên đề Đồng Bộ Quản Trị",
                "Tiêu đề đặc sắc cập nhật từ Admin",
                original.subtitle(),
                original.keyFacts(),
                original.deepDiveTitle(),
                original.deepDiveBody(),
                original.checklistTitle(),
                original.checklistItems(),
                original.linkedDestinations(),
                original.linkedSpecialties(),
                original.linkedArticles(),
                PublicationStatus.PUBLISHED
        );
        specialtyTopics.update("lich-dac-san-bon-mua", form);

        mvc.perform(get("/dac-san/chuyen-de/lich-dac-san-bon-mua"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Chuyên đề Đồng Bộ Quản Trị")))
                .andExpect(content().string(containsString("Tiêu đề đặc sắc cập nhật từ Admin")));
    }

    @Test
    void fieldHubAdminSyncsWithPublicDestinationsAndSpecialties() throws Exception {
        var newHubForm = new FieldHubForm();
        newHubForm.setSlug("htx-dong-bo-test");
        newHubForm.setName("HTX Nông Nghiệp Đồng Bộ Thử Nghiệm");
        newHubForm.setRoleBadge("OCOP 4 sao thử nghiệm");
        newHubForm.setLocation("Xã Nam Dương");
        newHubForm.setHighlight("Mô hình điểm liên kết chế biến nông sản sạch.");
        newHubForm.setVisitorGuide("Gọi điện hẹn trước 2 ngày.");
        newHubForm.setDestinationSlugs("lang-nghe-mi-chu");
        newHubForm.setSpecialtySlugs("mi-chu");
        newHubForm.setSourceLabel("Báo Bắc Ninh");
        newHubForm.setSourceUrl("https://dulichbacninh.gov.vn/htx-dong-bo");
        newHubForm.setStatus(PublicationStatus.PUBLISHED);
        newHubForm.setSortOrder(5);

        fieldHubs.create(newHubForm);

        mvc.perform(get("/dia-diem/lang-nghe-mi-chu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("HTX Nông Nghiệp Đồng Bộ Thử Nghiệm")))
                .andExpect(content().string(containsString("OCOP 4 sao thử nghiệm")));

        mvc.perform(get("/dac-san/mi-chu"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("HTX Nông Nghiệp Đồng Bộ Thử Nghiệm")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void tourAdminSyncsWithGuidePageAndBookingPage() throws Exception {
        var existing = tourEditor.find(2).orElseThrow();
        var updatedForm = new TourForm(
                existing.slug(),
                "Khóa tour Hồ Khuôn Thần & Mì Chũ Đồng Bộ Admin",
                "Tóm tắt khóa tour mới cập nhật từ Admin đồng bộ sang Cẩm nang và Đặt tour.",
                "Lịch trình chi tiết trọn ngày khám phá hồ Khuôn Thần và làng nghề mì Chũ Thủ Dương.",
                480,
                1,
                10,
                false,
                "450000",
                "người",
                null
        );
        tourEditor.saveContent(2, existing.revision(), updatedForm);
        var afterContent = tourEditor.find(2).orElseThrow();
        tourEditor.saveStop(2, afterContent.revision(), null,
                new TourStopForm(1, 50, null, "Chặng mới: Giao lưu trà chiều đồi thông", "16:30 – 17:15: Thưởng trà hoa vải bên hồ."));
        var afterStop = tourEditor.find(2).orElseThrow();
        tourEditor.publish(2, afterStop.revision());

        // 1. Trang Cẩm nang (/bai-viet) hiển thị khóa tour và chặng lịch trình mới kèm nút quay về Đặt tour
        mvc.perform(get("/bai-viet").param("tuTour", existing.slug()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Cẩm nang &amp; Lịch trình các khóa tour Lục Ngạn")))
                .andExpect(content().string(containsString("Khóa tour Hồ Khuôn Thần &amp; Mì Chũ Đồng Bộ Admin")))
                .andExpect(content().string(containsString("Tóm tắt khóa tour mới cập nhật từ Admin đồng bộ sang Cẩm nang và Đặt tour.")))
                .andExpect(content().string(containsString("Chặng mới: Giao lưu trà chiều đồi thông")))
                .andExpect(content().string(containsString("450.000")))
                .andExpect(content().string(containsString("/dat-tour?tour=" + existing.slug())));

        // 2. Trang Chi tiết Cẩm nang khóa tour (/bai-viet/{slug}) hiển thị lịch trình mới và link Đặt tour
        mvc.perform(get("/bai-viet/" + existing.slug()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khóa tour Hồ Khuôn Thần &amp; Mì Chũ Đồng Bộ Admin")))
                .andExpect(content().string(containsString("Chặng mới: Giao lưu trà chiều đồi thông")))
                .andExpect(content().string(containsString("/dat-tour?tour=" + existing.slug())));

        // 3. Trang Đặt tour (/dat-tour) đồng bộ tên khóa tour, giá mới và nút sang trang Cẩm nang tìm hiểu
        mvc.perform(get("/dat-tour"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khóa tour Hồ Khuôn Thần &amp; Mì Chũ Đồng Bộ Admin")))
                .andExpect(content().string(containsString("450000")))
                .andExpect(content().string(containsString("/bai-viet?tuTour=" + existing.slug() + "#khoa-tour-" + existing.slug())));

        // 4. Trang Quản trị (/admin/tour và /admin/bai-viet) đồng bộ danh sách khóa tour & số chặng
        mvc.perform(get("/admin/tour"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Quản trị Cẩm nang &amp; Lịch trình các khóa tour")))
                .andExpect(content().string(containsString("Khóa tour Hồ Khuôn Thần &amp; Mì Chũ Đồng Bộ Admin")))
                .andExpect(content().string(containsString("5 chặng lịch trình")));

        mvc.perform(get("/admin/bai-viet"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Quản trị Cẩm nang &amp; Lịch trình các khóa tour")))
                .andExpect(content().string(containsString("Khóa tour Hồ Khuôn Thần &amp; Mì Chũ Đồng Bộ Admin")));
    }

    @Test
    @WithMockUser(username = "admin@lucngan.vn", roles = "ADMIN")
    void adminTourFullLifecycleCreatePublishReorderLockDuplicateAndDashboardSync() throws Exception {
        // 1. Tạo mới & Công bố đồng bộ ngay 1 khóa tour qua POST /admin/tour/moi (publishNow=true)
        mvc.perform(post("/admin/tour/moi")
                        .with(csrf())
                        .param("title", "Khóa tour Săn Mây Hồ Cấm Sơn Mới")
                        .param("slug", "khoa-tour-san-may-ho-cam-son")
                        .param("summary", "Trải nghiệm săn mây bình minh và du thuyền lòng hồ Cấm Sơn.")
                        .param("description", "Lịch trình trọn ngày khám phá đảo nổi Hồ Cấm Sơn và ẩm thực vùng cao.")
                        .param("durationMinutes", "540")
                        .param("minGroup", "1")
                        .param("maxGroup", "12")
                        .param("referencePrice", "520000")
                        .param("priceUnit", "người")
                        .param("coverAsset", "ho-cam-son.webp")
                        .param("initialStopTitle", "Chặng 1: Đón bình minh tại bến thuyền Hồ Cấm Sơn")
                        .param("initialStopNote", "06:30 – 09:00: Ngắm sương sớm trên mặt hồ rộng 2.600 ha.")
                        .param("publishNow", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/admin/tour/*"));

        // Kiểm tra khóa tour mới lập tức xuất hiện trên cả trang Cẩm nang (/bai-viet), Đặt tour (/dat-tour) và Tổng quan Admin (/admin)
        mvc.perform(get("/bai-viet"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khóa tour Săn Mây Hồ Cấm Sơn Mới")))
                .andExpect(content().string(containsString("Chặng 1: Đón bình minh tại bến thuyền Hồ Cấm Sơn")))
                .andExpect(content().string(containsString("520.000")));

        mvc.perform(get("/dat-tour"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Khóa tour Săn Mây Hồ Cấm Sơn Mới")))
                .andExpect(content().string(containsString("tour:khoa-tour-san-may-ho-cam-son")));

        mvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Điều hành nhanh các Khóa tour &amp; Lịch trình Cẩm nang")))
                .andExpect(content().string(containsString("Khóa tour Săn Mây Hồ Cấm Sơn Mới")));

        // 2. Nhân bản khóa tour số 1 và xóa bản nháp
        var dupResult = mvc.perform(post("/admin/tour/1/nhan-ban").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String dupUrl = dupResult.getResponse().getRedirectedUrl();
        int dupId = Integer.parseInt(dupUrl.substring(dupUrl.lastIndexOf('/') + 1));

        mvc.perform(get("/admin/tour/" + dupId))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("(Bản sao)")));

        mvc.perform(post("/admin/tour/" + dupId + "/xoa").with(csrf()))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get("/admin/tour/" + dupId))
                .andExpect(status().isNotFound());

        // 3. Khóa nhận đặt trực tiếp từ trang quản trị khóa tour (/admin/tour/1/khoa) và kiểm tra đồng bộ
        mvc.perform(post("/admin/tour/1/khoa")
                        .with(csrf())
                        .param("locked", "true")
                        .param("reason", "Tạm khóa bảo trì vườn vải sinh thái"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get("/bai-viet"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tạm khóa bảo trì vườn vải sinh thái")));

        mvc.perform(post("/admin/tour/1/khoa")
                        .with(csrf())
                        .param("locked", "false"))
                .andExpect(status().is3xxRedirection());

        mvc.perform(get("/bai-viet"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Tạm khóa bảo trì vườn vải sinh thái"))));
    }
}
