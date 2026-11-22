package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import vn.edu.lucngan.dto.ArticleTopicForm;
import vn.edu.lucngan.dto.ArticleTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.ArticleTopicRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ArticleTopicCatalogTest {
    private final ArticleTopicRepository repository = mock(ArticleTopicRepository.class);
    private final ArticleTopicCatalog catalog = new ArticleTopicCatalog(repository);

    @Test
    void previewFallbackReturnsAllSixArticleTopicsAndParsesStructuredFields() {
        var pages = catalog.publishedPages();

        assertThat(pages).extracting(ArticleTopicPage::slug).containsExactly(
                "lich-trinh-tu-di-mot-ngay",
                "hanh-trinh-cuoi-tuan-cam-son",
                "kinh-nghiem-di-cung-gia-dinh-tre-nho",
                "cam-nang-di-luc-ngan-bon-mua",
                "meo-chup-anh-va-mang-qua-ve",
                "cap-nhat-thong-tin-va-nguon-chinh-thuc"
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
                .containsExactly(ArticleTopicPage.Topic.values());
        assertThat(catalog.findPublished("lich-trinh-tu-di-mot-ngay")).isPresent();
        assertThat(catalog.findPublished("khong-ton-tai")).isEmpty();
        assertThat(catalog.findPublished("Bad Slug!")).isEmpty();
    }

    @Test
    void databaseModeReadsFromSqlRepositoryWhenTableIsReady() {
        var stored = ArticleTopicDemo.PAGES.get(0);
        when(repository.databaseConfigured()).thenReturn(true);
        when(repository.available()).thenReturn(true);
        when(repository.findPublished()).thenReturn(List.of(stored));
        when(repository.findPublishedBySlug("lich-trinh-tu-di-mot-ngay")).thenReturn(Optional.of(stored));

        assertThat(catalog.databaseReady()).isTrue();
        assertThat(catalog.publishedPages()).containsExactly(stored);
        assertThat(catalog.findPublished("lich-trinh-tu-di-mot-ngay")).contains(stored);
    }

    @Test
    void updateNormalizesCrossLinksAndRejectsInvalidSlugs() {
        var existing = ArticleTopicDemo.PAGES.get(0);
        when(repository.available()).thenReturn(true);
        when(repository.findBySlug("lich-trinh-tu-di-mot-ngay")).thenReturn(Optional.of(existing));
        when(repository.update(any())).thenReturn(1);

        var badForm = new ArticleTopicForm(
                "Chuyên đề 01", "Tiêu đề mới", "Mô tả mới",
                "Mục: Chi tiết", "Phân tích", "Đoạn phân tích",
                "Bảng kiểm", "Bước 1: Kiểm tra",
                "Vuon Vai!", "vai-thieu", "chuan-bi-cho-chuyen-di-trong-ngay",
                PublicationStatus.PUBLISHED
        );
        assertThatThrownBy(() -> catalog.update("lich-trinh-tu-di-mot-ngay", badForm))
                .isInstanceOf(IllegalArgumentException.class);

        var goodForm = new ArticleTopicForm(
                "  Chuyên đề 01 · Cập nhật  ",
                "  Thiết kế chuyến đi 1 ngày  ",
                "  Mô tả đã cập nhật.  ",
                "  Nhịp buổi sáng: 06:00 – 10:30  ",
                "  Phân tích chuyên sâu  ",
                "  Đoạn 1.\n\nĐoạn 2.  ",
                "  Bảng kiểm chuẩn bị  ",
                "  Bước 1: Chọn điểm trọng tâm  ",
                "vuon-vai-luc-ngan, ho-khuon-than, vuon-vai-luc-ngan",
                " vai-thieu  mi-chu ",
                "chuan-bi-cho-chuyen-di-trong-ngay, chuan-bi-cho-chuyen-di-trong-ngay",
                PublicationStatus.DRAFT
        );
        catalog.update("lich-trinh-tu-di-mot-ngay", goodForm);

        var captor = ArgumentCaptor.forClass(ArticleTopicPage.class);
        verify(repository).update(captor.capture());
        ArticleTopicPage saved = captor.getValue();
        assertThat(saved.eyebrow()).isEqualTo("Chuyên đề 01 · Cập nhật");
        assertThat(saved.linkedDestinations()).isEqualTo("vuon-vai-luc-ngan,ho-khuon-than");
        assertThat(saved.linkedSpecialties()).isEqualTo("vai-thieu,mi-chu");
        assertThat(saved.linkedArticles()).isEqualTo("chuan-bi-cho-chuyen-di-trong-ngay");
        assertThat(saved.status()).isEqualTo(PublicationStatus.DRAFT);
    }
}
