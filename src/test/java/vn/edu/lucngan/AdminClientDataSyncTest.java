package vn.edu.lucngan;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.EditorialForm;
import vn.edu.lucngan.dto.FieldHubForm;
import vn.edu.lucngan.dto.SpecialtyTopicForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.service.DestinationEditor;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.FieldHubCatalog;
import vn.edu.lucngan.service.SpecialtyDemo;
import vn.edu.lucngan.service.SpecialtyTopicCatalog;
import vn.edu.lucngan.service.TourEditor;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
    private EditorialService editorialService;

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
    void editorialAdminSyncsWithPublicArticles() throws Exception {
        var existing = editorialService.edit(EditorialEntry.Module.ARTICLE, 1L).orElseThrow();
        var form = EditorialForm.from(existing.content());
        form.setTitle("Tiêu đề bài viết sửa từ Admin");
        form.setSummary("Tóm tắt mới kiểm thử đồng bộ admin.");

        editorialService.saveDraft(existing, existing.revision(), form, null);
        var updatedDraft = editorialService.edit(EditorialEntry.Module.ARTICLE, 1L).orElseThrow();
        editorialService.publish(updatedDraft, updatedDraft.revision());

        mvc.perform(get("/bai-viet"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tiêu đề bài viết sửa từ Admin")))
                .andExpect(content().string(containsString("Tóm tắt mới kiểm thử đồng bộ admin.")));

        mvc.perform(get("/bai-viet/" + existing.slug()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tiêu đề bài viết sửa từ Admin")));
    }
}
