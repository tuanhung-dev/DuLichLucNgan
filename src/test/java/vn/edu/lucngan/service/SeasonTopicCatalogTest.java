package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import vn.edu.lucngan.dto.SeasonGuideSection;
import vn.edu.lucngan.dto.SeasonTopicForm;
import vn.edu.lucngan.dto.SeasonTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.SeasonTopicRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SeasonTopicCatalogTest {
    private final SeasonTopicRepository repository = mock(SeasonTopicRepository.class);
    private final SeasonTopicCatalog catalog = new SeasonTopicCatalog(repository);

    @Test
    void previewFallbackReturnsAllSixTopicsAndParsesStructuredFields() {
        var pages = catalog.publishedPages();

        assertThat(pages).extracting(SeasonTopicPage::slug).containsExactly(
                "nhip-mua-vai",
                "cau-chuyen-vai-thieu",
                "chuan-bi-ghe-vuon",
                "diem-dung-mua-vai",
                "mua-vai-mang-ve",
                "mua-vai-2026"
        );
        assertThat(pages).allSatisfy(page -> {
            assertThat(page.guideTopic()).isPresent();
            assertThat(page.factItems()).isNotEmpty();
            assertThat(page.deepDiveParagraphs()).hasSizeGreaterThanOrEqualTo(3);
            assertThat(page.checklistEntries()).isNotEmpty();
            assertThat(page.destinationSlugs()).isNotEmpty();
            assertThat(page.specialtySlugs()).isNotEmpty();
            assertThat(page.articleSlugs()).isNotEmpty();
        });
        assertThat(pages).extracting(page -> page.guideTopic().orElseThrow())
                .containsExactly(SeasonGuideSection.Topic.values());
        assertThat(catalog.findPublished("nhip-mua-vai")).isPresent();
        assertThat(catalog.findPublished("khong-ton-tai")).isEmpty();
        assertThat(catalog.findPublished("Bad Slug!")).isEmpty();
    }

    @Test
    void databaseModeReadsFromSqlRepositoryWhenTableIsReady() {
        var stored = SeasonTopicDemo.PAGES.get(0);
        when(repository.databaseConfigured()).thenReturn(true);
        when(repository.available()).thenReturn(true);
        when(repository.findPublished()).thenReturn(List.of(stored));
        when(repository.findPublishedBySlug("nhip-mua-vai")).thenReturn(Optional.of(stored));

        assertThat(catalog.databaseReady()).isTrue();
        assertThat(catalog.publishedPages()).containsExactly(stored);
        assertThat(catalog.findPublished("nhip-mua-vai")).contains(stored);
    }

    @Test
    void updateNormalizesCrossLinksAndRejectsInvalidSlugs() {
        var existing = SeasonTopicDemo.PAGES.get(0);
        when(repository.available()).thenReturn(true);
        when(repository.findBySlug("nhip-mua-vai")).thenReturn(Optional.of(existing));
        when(repository.update(any())).thenReturn(1);

        var badForm = new SeasonTopicForm(
                "Chuyên đề 01", "Tiêu đề mới", "Mô tả mới",
                "Mục: Chi tiết", "Phân tích", "Đoạn phân tích",
                "Bảng kiểm", "Bước 1: Làm theo hướng dẫn",
                "Vuon Vai!", "vai-thieu", "doc-lich-mua-vai-luc-ngan",
                PublicationStatus.PUBLISHED
        );
        assertThatThrownBy(() -> catalog.update("nhip-mua-vai", badForm))
                .isInstanceOf(IllegalArgumentException.class);

        var goodForm = new SeasonTopicForm(
                "  Chuyên đề 01 · Cập nhật  ",
                "  Từ vải chín sớm đến chính vụ  ",
                "  Mô tả đã cập nhật.  ",
                "  Khung thu hoạch: Tháng 5 – Tháng 7  ",
                "  Phân tích chuyên sâu  ",
                "  Đoạn 1.\n\nĐoạn 2.  ",
                "  Bảng kiểm chuẩn bị  ",
                "  Bước 1: Liên hệ nhà vườn  ",
                "vuon-vai-luc-ngan, ho-khuon-than, vuon-vai-luc-ngan",
                " vai-thieu  mat-ong ",
                "doc-lich-mua-vai-luc-ngan, doc-lich-mua-vai-luc-ngan",
                PublicationStatus.DRAFT
        );
        catalog.update("nhip-mua-vai", goodForm);

        var captor = ArgumentCaptor.forClass(SeasonTopicPage.class);
        verify(repository).update(captor.capture());
        SeasonTopicPage saved = captor.getValue();
        assertThat(saved.eyebrow()).isEqualTo("Chuyên đề 01 · Cập nhật");
        assertThat(saved.linkedDestinations()).isEqualTo("vuon-vai-luc-ngan,ho-khuon-than");
        assertThat(saved.linkedSpecialties()).isEqualTo("vai-thieu,mat-ong");
        assertThat(saved.linkedArticles()).isEqualTo("doc-lich-mua-vai-luc-ngan");
        assertThat(saved.status()).isEqualTo(PublicationStatus.DRAFT);
    }
}
