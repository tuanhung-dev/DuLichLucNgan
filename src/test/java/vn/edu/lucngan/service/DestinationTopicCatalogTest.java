package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import vn.edu.lucngan.dto.DestinationTopicForm;
import vn.edu.lucngan.dto.DestinationTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.DestinationTopicRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DestinationTopicCatalogTest {
    private final DestinationTopicRepository repository = mock(DestinationTopicRepository.class);
    private final DestinationTopicCatalog catalog = new DestinationTopicCatalog(repository);

    @Test
    void previewFallbackReturnsAllSixDestinationTopicsAndParsesStructuredFields() {
        var pages = catalog.publishedPages();

        assertThat(pages).extracting(DestinationTopicPage::slug).containsExactly(
                "ho-nuoc-va-sinh-thai",
                "vuon-cay-an-qua-bon-mua",
                "lang-nghe-thu-duong",
                "di-tich-den-ha-chua-am-vai",
                "cho-phien-va-van-hoa-vung-cao",
                "cung-duong-va-di-chuyen"
        );
        assertThat(pages).allSatisfy(page -> {
            assertThat(page.topicInfo()).isPresent();
            assertThat(page.factItems()).isNotEmpty();
            assertThat(page.deepDiveParagraphs()).hasSizeGreaterThanOrEqualTo(3);
            assertThat(page.checklistEntries()).isNotEmpty();
            assertThat(page.destinationSlugs()).isNotEmpty();
            assertThat(page.specialtySlugs()).isNotEmpty();
            assertThat(page.articleSlugs()).isNotEmpty();
        });
        assertThat(pages).extracting(page -> page.topicInfo().orElseThrow())
                .containsExactly(DestinationTopicPage.Topic.values());
        assertThat(catalog.findPublished("ho-nuoc-va-sinh-thai")).isPresent();
        assertThat(catalog.findPublished("khong-ton-tai")).isEmpty();
        assertThat(catalog.findPublished("Bad Slug!")).isEmpty();
    }

    @Test
    void databaseModeReadsFromSqlRepositoryWhenTableIsReady() {
        var stored = DestinationTopicDemo.PAGES.get(0);
        when(repository.databaseConfigured()).thenReturn(true);
        when(repository.available()).thenReturn(true);
        when(repository.findPublished()).thenReturn(List.of(stored));
        when(repository.findPublishedBySlug("ho-nuoc-va-sinh-thai")).thenReturn(Optional.of(stored));

        assertThat(catalog.databaseReady()).isTrue();
        assertThat(catalog.publishedPages()).containsExactly(stored);
        assertThat(catalog.findPublished("ho-nuoc-va-sinh-thai")).contains(stored);
    }

    @Test
    void updateNormalizesCrossLinksAndRejectsInvalidSlugs() {
        var existing = DestinationTopicDemo.PAGES.get(0);
        when(repository.available()).thenReturn(true);
        when(repository.findBySlug("ho-nuoc-va-sinh-thai")).thenReturn(Optional.of(existing));
        when(repository.update(any())).thenReturn(1);

        var badForm = new DestinationTopicForm(
                "Chuyên đề 01", "Tiêu đề mới", "Mô tả mới",
                "Mục: Chi tiết", "Phân tích", "Đoạn phân tích",
                "Bảng kiểm", "Bước 1: Kiểm tra",
                "Ho Khuon Than!", "vai-thieu", "tu-vuon-vai-den-ho-khuon-than",
                PublicationStatus.PUBLISHED
        );
        assertThatThrownBy(() -> catalog.update("ho-nuoc-va-sinh-thai", badForm))
                .isInstanceOf(IllegalArgumentException.class);

        var goodForm = new DestinationTopicForm(
                "  Chuyên đề 01 · Cập nhật  ",
                "  Hồ Khuôn Thần & Hồ Cấm Sơn  ",
                "  Mô tả đã cập nhật.  ",
                "  Hồ Khuôn Thần: Rộng 240 ha  ",
                "  Phân tích chuyên sâu  ",
                "  Đoạn 1.\n\nĐoạn 2.  ",
                "  Bảng kiểm tham quan hồ  ",
                "  Bước 1: Mặc áo phao khi đi thuyền  ",
                "ho-khuon-than, ho-cam-son, ho-khuon-than",
                " vai-thieu  mat-ong ",
                "tu-vuon-vai-den-ho-khuon-than, tu-vuon-vai-den-ho-khuon-than",
                PublicationStatus.DRAFT
        );
        catalog.update("ho-nuoc-va-sinh-thai", goodForm);

        var captor = ArgumentCaptor.forClass(DestinationTopicPage.class);
        verify(repository).update(captor.capture());
        DestinationTopicPage saved = captor.getValue();
        assertThat(saved.eyebrow()).isEqualTo("Chuyên đề 01 · Cập nhật");
        assertThat(saved.linkedDestinations()).isEqualTo("ho-khuon-than,ho-cam-son");
        assertThat(saved.linkedSpecialties()).isEqualTo("vai-thieu,mat-ong");
        assertThat(saved.linkedArticles()).isEqualTo("tu-vuon-vai-den-ho-khuon-than");
        assertThat(saved.status()).isEqualTo(PublicationStatus.DRAFT);
    }
}
