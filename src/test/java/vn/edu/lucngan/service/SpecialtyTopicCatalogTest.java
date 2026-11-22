package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import vn.edu.lucngan.dto.SpecialtyTopicForm;
import vn.edu.lucngan.dto.SpecialtyTopicPage;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.SpecialtyTopicRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SpecialtyTopicCatalogTest {
    private final SpecialtyTopicRepository repository = mock(SpecialtyTopicRepository.class);
    private final SpecialtyTopicCatalog catalog = new SpecialtyTopicCatalog(repository);

    @Test
    void previewFallbackReturnsAllSixSpecialtyTopicsAndParsesStructuredFields() {
        var pages = catalog.publishedPages();

        assertThat(pages).extracting(SpecialtyTopicPage::slug).containsExactly(
                "lich-dac-san-bon-mua",
                "cam-buoi-va-trai-cay-co-mui",
                "nghe-lam-mi-gao-chu",
                "mat-ong-va-san-vat-che-bien",
                "am-thuc-vung-cao-va-cho-phien",
                "cam-nang-chon-qua-va-truy-xuat"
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
                .containsExactly(SpecialtyTopicPage.Topic.values());
        assertThat(catalog.findPublished("lich-dac-san-bon-mua")).isPresent();
        assertThat(catalog.findPublished("khong-ton-tai")).isEmpty();
        assertThat(catalog.findPublished("Bad Slug!")).isEmpty();
    }

    @Test
    void databaseModeReadsFromSqlRepositoryWhenTableIsReady() {
        var stored = SpecialtyTopicDemo.PAGES.get(0);
        when(repository.databaseConfigured()).thenReturn(true);
        when(repository.available()).thenReturn(true);
        when(repository.findPublished()).thenReturn(List.of(stored));
        when(repository.findPublishedBySlug("lich-dac-san-bon-mua")).thenReturn(Optional.of(stored));

        assertThat(catalog.databaseReady()).isTrue();
        assertThat(catalog.publishedPages()).containsExactly(stored);
        assertThat(catalog.findPublished("lich-dac-san-bon-mua")).contains(stored);
    }

    @Test
    void relatedReadingUsesOnlyAvailablePublishedTopicsInDatabaseMode() {
        when(repository.databaseConfigured()).thenReturn(true);
        assertThat(catalog.readingFor("mi-chu")).isEmpty();

        when(repository.available()).thenReturn(true);
        var noodleTopic = SpecialtyTopicDemo.PAGES.stream()
                .filter(topic -> topic.slug().equals("nghe-lam-mi-gao-chu"))
                .findFirst().orElseThrow();
        when(repository.findPublished()).thenReturn(List.of(noodleTopic));
        assertThat(catalog.readingFor("mi-chu")).containsExactly(noodleTopic);
        assertThat(catalog.readingFor("mat-ong")).isEmpty();
    }

    @Test
    void updateNormalizesCrossLinksAndRejectsInvalidSlugs() {
        var existing = SpecialtyTopicDemo.PAGES.get(0);
        when(repository.available()).thenReturn(true);
        when(repository.findBySlug("lich-dac-san-bon-mua")).thenReturn(Optional.of(existing));
        when(repository.update(any())).thenReturn(1);

        var badForm = new SpecialtyTopicForm(
                "Chuyên đề 01", "Tiêu đề mới", "Mô tả mới",
                "Mục: Chi tiết", "Phân tích", "Đoạn phân tích",
                "Bảng kiểm", "Bước 1: Kiểm tra",
                "Lang Nghe!", "mi-chu", "chon-dac-san-lam-qua",
                PublicationStatus.PUBLISHED
        );
        assertThatThrownBy(() -> catalog.update("lich-dac-san-bon-mua", badForm))
                .isInstanceOf(IllegalArgumentException.class);

        var goodForm = new SpecialtyTopicForm(
                "  Chuyên đề 01 · Cập nhật  ",
                "  Lịch đặc sản bốn mùa  ",
                "  Mô tả đã cập nhật.  ",
                "  Mùa Xuân: Mật ong hoa vải  ",
                "  Phân tích chuyên sâu  ",
                "  Đoạn 1.\n\nĐoạn 2.  ",
                "  Bảng kiểm chọn quà  ",
                "  Bước 1: Đọc nhãn bao bì  ",
                "lang-nghe-mi-chu, vuon-vai-luc-ngan, lang-nghe-mi-chu",
                " mi-chu  mat-ong ",
                "chon-dac-san-lam-qua, chon-dac-san-lam-qua",
                PublicationStatus.DRAFT
        );
        catalog.update("lich-dac-san-bon-mua", goodForm);

        var captor = ArgumentCaptor.forClass(SpecialtyTopicPage.class);
        verify(repository).update(captor.capture());
        SpecialtyTopicPage saved = captor.getValue();
        assertThat(saved.eyebrow()).isEqualTo("Chuyên đề 01 · Cập nhật");
        assertThat(saved.linkedDestinations()).isEqualTo("lang-nghe-mi-chu,vuon-vai-luc-ngan");
        assertThat(saved.linkedSpecialties()).isEqualTo("mi-chu,mat-ong");
        assertThat(saved.linkedArticles()).isEqualTo("chon-dac-san-lam-qua");
        assertThat(saved.status()).isEqualTo(PublicationStatus.DRAFT);
    }
}
