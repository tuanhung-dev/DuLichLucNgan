package vn.edu.lucngan.service;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.EditorialEntry.Content;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.EditorialEntry.Topic;
import vn.edu.lucngan.dto.EditorialForm;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.EditorialRepository;
import vn.edu.lucngan.service.LocalImageStorage.Folder;
import vn.edu.lucngan.service.LocalImageStorage.StoredImage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EditorialServiceTest {
    private static final Module ARTICLES = Module.ARTICLE;
    private static final LocalDateTime DATE = LocalDateTime.of(2026, 11, 17, 0, 0);
    private final EditorialRepository repository = mock(EditorialRepository.class);
    private final LocalImageStorage storage = mock(LocalImageStorage.class);
    private final EditorialService service = new EditorialService(repository, storage);

    @Test
    void stagedTitleRemainsPrivateAndPublishedMetadataFeedsHome() {
        var entry = entry(new Content("Đợi duyệt", Topic.SEASON, "Tóm tắt mới", "Bài mới",
                "draft.png", null, "Ảnh nháp", "", false, 20));
        when(repository.databaseConfigured()).thenReturn(true);
        when(repository.available(ARTICLES)).thenReturn(true);
        when(repository.published(ARTICLES)).thenReturn(List.of(entry));
        when(repository.entries(ARTICLES)).thenReturn(List.of(entry));

        assertThat(service.browse(ARTICLES, "dac san", Topic.GUIDE, 100).items()).containsExactly(entry);
        assertThat(service.browse(ARTICLES, "doi duyet", null, 1).items()).isEmpty();
        assertThat(service.featured(ARTICLES)).containsExactly(entry);
        assertThat(service.manage(ARTICLES, "doi duyet", PublicationStatus.PUBLISHED, 1).items()).containsExactly(entry);
    }

    @Test
    void overviewLimitsPreviewsWhileTheTopicPageShowsAllPublishedItems() {
        var topics = service.topics(Module.GALLERY);

        assertThat(topics).extracting(EditorialService.TopicPreview::topic)
                .containsExactly(Topic.SEASON, Topic.LANDSCAPE, Topic.SPECIALTY);
        var specialties = topics.get(2);
        assertThat(specialties.total()).isEqualTo(4);
        assertThat(specialties.entries()).hasSize(3);
        assertThat(service.browse(Module.GALLERY, "mat ong", Topic.SPECIALTY, 1).items())
                .extracting(EditorialEntry::slug).containsExactly("mat-ong-ben-hoa");
    }

    @Test
    void replacingDraftDoesNotDeleteImageUsedByPublishedCopy() throws Exception {
        var entry = entry(null);
        var upload = new MockMultipartFile("image", "new.png", "image/png", new byte[] {1});
        var form = EditorialForm.from(entry.content());
        when(storage.store(Folder.ARTICLES, upload)).thenReturn(new StoredImage("new.png", "image/png"));
        when(repository.saveDraft(eq(ARTICLES), eq(1L), eq(3), any())).thenReturn(true);

        service.saveDraft(entry, 3, form, upload);

        verify(storage, never()).delete(Folder.ARTICLES, "public.png");
        verify(repository, never()).publish(eq(ARTICLES), eq(1L), eq(3), any());
    }

    @Test
    void concurrentDraftWriteRemovesOnlyTheUnreferencedUpload() throws Exception {
        var entry = entry(null);
        var upload = new MockMultipartFile("image", "new.png", "image/png", new byte[] {1});
        var form = EditorialForm.from(entry.content());
        when(storage.store(Folder.ARTICLES, upload)).thenReturn(new StoredImage("new.png", "image/png"));

        assertThatThrownBy(() -> service.saveDraft(entry, 3, form, upload))
                .isInstanceOf(EditorialService.StaleEntry.class);
        verify(storage).delete(Folder.ARTICLES, "new.png");
        verify(storage, never()).delete(Folder.ARTICLES, "public.png");
    }

    @Test
    void publishesSavedDraftBeforeRemovingOldCover() throws Exception {
        var draft = new Content("Đợi duyệt", Topic.SEASON, "Tóm tắt mới", "Bài mới",
                "draft.png", null, "Ảnh nháp", "", true, 20);
        when(repository.publish(ARTICLES, 1L, 3, draft)).thenReturn(true);

        service.publish(entry(draft), 3);

        var inOrder = inOrder(repository, storage);
        inOrder.verify(repository).publish(ARTICLES, 1L, 3, draft);
        inOrder.verify(storage).delete(Folder.ARTICLES, "public.png");
    }

    @Test
    void normalizesCrossLinksAndRejectsUnsafeSourceUrlsWhenSavingDraft() throws Exception {
        var entry = entry(null);
        var badSourceForm = EditorialForm.from(entry.content());
        badSourceForm.setSourceTitle("Cổng thông tin");
        badSourceForm.setSourceUrl("http://example.com/unverified");

        assertThatThrownBy(() -> service.saveDraft(entry, 3, badSourceForm, null))
                .isInstanceOf(EditorialService.InvalidField.class)
                .extracting("field").isEqualTo("sourceUrl");

        var badSlugForm = EditorialForm.from(entry.content());
        badSlugForm.setLinkedDestinations("Vuon Vai!");
        assertThatThrownBy(() -> service.saveDraft(entry, 3, badSlugForm, null))
                .isInstanceOf(EditorialService.InvalidField.class)
                .extracting("field").isEqualTo("linkedDestinations");

        var form = EditorialForm.from(entry.content());
        form.setLinkedDestinations("vuon-vai-luc-ngan, ho-khuon-than, vuon-vai-luc-ngan");
        form.setLinkedSpecialties(" vai-thieu  mi-chu ");
        form.setSourceTitle("Sở Văn hóa, Thể thao và Du lịch Bắc Ninh");
        form.setSourceUrl("https://svhttdl.bacninh.gov.vn/tin-tuc");
        when(repository.saveDraft(eq(ARTICLES), eq(1L), eq(3), any())).thenReturn(true);

        service.saveDraft(entry, 3, form, null);

        var captor = ArgumentCaptor.forClass(Content.class);
        verify(repository).saveDraft(eq(ARTICLES), eq(1L), eq(3), captor.capture());
        Content saved = captor.getValue();
        assertThat(saved.linkedDestinations()).isEqualTo("vuon-vai-luc-ngan,ho-khuon-than");
        assertThat(saved.linkedSpecialties()).isEqualTo("vai-thieu,mi-chu");
        assertThat(saved.sourceTitle()).isEqualTo("Sở Văn hóa, Thể thao và Du lịch Bắc Ninh");
        assertThat(saved.sourceUrl()).isEqualTo("https://svhttdl.bacninh.gov.vn/tin-tuc");
    }

    @Test
    void articlesForDestinationAndSpecialtyMatchDatabaseCrossLinks() {
        var linked = new EditorialEntry(99L, ARTICLES, "hanh-trinh-kham-pha",
                new Content("Hành trình mới", Topic.GUIDE, "Tóm tắt", "Nội dung chi tiết",
                        "public.png", null, "Ảnh bài viết", "", false, 5,
                        "vuon-vai-luc-ngan,ho-khuon-than", "vai-thieu,mat-ong",
                        "Du lịch Bắc Ninh", "https://dulichbacninh.gov.vn/bai-viet"),
                PublicationStatus.PUBLISHED, null, 1, DATE, DATE);
        when(repository.databaseConfigured()).thenReturn(true);
        when(repository.available(ARTICLES)).thenReturn(true);
        when(repository.published(ARTICLES)).thenReturn(List.of(linked));

        assertThat(service.articlesForDestination("ho-khuon-than")).containsExactly(linked);
        assertThat(service.articlesForDestination("khong-co")).isEmpty();
        assertThat(service.articlesForSpecialty("mat-ong")).containsExactly(linked);
        assertThat(service.articlesForSpecialty("mi-chu")).isEmpty();
    }

    private static EditorialEntry entry(Content draft) {
        return new EditorialEntry(1L, ARTICLES, "chon-dac-san",
                new Content("Đặc sản làm quà", Topic.GUIDE, "Tóm tắt", "Nội dung",
                        "public.png", null, "Ảnh công khai", "", true, 10),
                PublicationStatus.PUBLISHED, draft, 3, DATE, DATE);
    }
}
