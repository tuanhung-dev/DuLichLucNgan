package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import vn.edu.lucngan.dto.HomeTopicForm;
import vn.edu.lucngan.dto.HomeTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.HomeTopicRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HomeTopicCatalogTest {
    private final HomeTopicRepository repository = mock(HomeTopicRepository.class);
    private final HomeTopicCatalog catalog = new HomeTopicCatalog(repository);

    @Test
    void previewFallbackReturnsAllSixHomeTopicsAndParsesStructuredFields() {
        var pages = catalog.publishedPages();

        assertThat(pages).extracting(HomeTopicPage::slug).containsExactly(
                "tong-quan-vung-dat-luc-ngan",
                "hanh-trinh-bon-mua-luc-ngan",
                "tam-diem-mua-vai-thieu",
                "he-sinh-thai-dac-san-va-qua-tang",
                "du-lich-sinh-thai-va-di-san",
                "len-ke-hoach-va-cung-duong-tu-di"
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
                .containsExactly(HomeTopicPage.Topic.values());
        assertThat(catalog.findPublished("tong-quan-vung-dat-luc-ngan")).isPresent();
        assertThat(catalog.findPublished("khong-ton-tai")).isEmpty();
        assertThat(catalog.findPublished("Bad Slug!")).isEmpty();
    }

    @Test
    void databaseModeReadsFromSqlRepositoryWhenTableIsReady() {
        var stored = HomeTopicDemo.PAGES.get(0);
        when(repository.databaseConfigured()).thenReturn(true);
        when(repository.available()).thenReturn(true);
        when(repository.findPublished()).thenReturn(List.of(stored));
        when(repository.findPublishedBySlug("tong-quan-vung-dat-luc-ngan")).thenReturn(Optional.of(stored));

        assertThat(catalog.databaseReady()).isTrue();
        assertThat(catalog.publishedPages()).containsExactly(stored);
        assertThat(catalog.findPublished("tong-quan-vung-dat-luc-ngan")).contains(stored);
    }

    @Test
    void updateNormalizesCrossLinksAndRejectsInvalidSlugs() {
        var existing = HomeTopicDemo.PAGES.get(0);
        when(repository.available()).thenReturn(true);
        when(repository.findBySlug("tong-quan-vung-dat-luc-ngan")).thenReturn(Optional.of(existing));
        when(repository.update(any())).thenReturn(1);

        var badForm = new HomeTopicForm(
                "Chuyên đề 01", "Tiêu đề mới", "Mô tả mới",
                "Mục: Chi tiết", "Phân tích", "Đoạn phân tích",
                "Bảng kiểm", "Bước 1: Kiểm tra",
                "Vuon Vai!", "vai-thieu", "doc-lich-mua-vai-luc-ngan",
                PublicationStatus.PUBLISHED
        );
        assertThatThrownBy(() -> catalog.update("tong-quan-vung-dat-luc-ngan", badForm))
                .isInstanceOf(IllegalArgumentException.class);

        var goodForm = new HomeTopicForm(
                "  Chuyên đề 01 · Cập nhật  ",
                "  Bức tranh toàn cảnh Lục Ngạn  ",
                "  Mô tả đã cập nhật.  ",
                "  Vị trí: Bắc Ninh  ",
                "  Phân tích chuyên sâu  ",
                "  Đoạn 1.\n\nĐoạn 2.  ",
                "  Bảng kiểm chuẩn bị  ",
                "  Bước 1: Xem bản đồ  ",
                "vuon-vai-luc-ngan, ho-khuon-than, vuon-vai-luc-ngan",
                " vai-thieu  mi-chu ",
                "doc-lich-mua-vai-luc-ngan, doc-lich-mua-vai-luc-ngan",
                PublicationStatus.DRAFT
        );
        catalog.update("tong-quan-vung-dat-luc-ngan", goodForm);

        var captor = ArgumentCaptor.forClass(HomeTopicPage.class);
        verify(repository).update(captor.capture());
        HomeTopicPage saved = captor.getValue();
        assertThat(saved.eyebrow()).isEqualTo("Chuyên đề 01 · Cập nhật");
        assertThat(saved.linkedDestinations()).isEqualTo("vuon-vai-luc-ngan,ho-khuon-than");
        assertThat(saved.linkedSpecialties()).isEqualTo("vai-thieu,mi-chu");
        assertThat(saved.linkedArticles()).isEqualTo("doc-lich-mua-vai-luc-ngan");
        assertThat(saved.status()).isEqualTo(PublicationStatus.DRAFT);
    }
}
