package vn.edu.lucngan.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.dto.SeasonBlock;
import vn.edu.lucngan.dto.SeasonGuideSection;
import vn.edu.lucngan.dto.SeasonPhoto;
import vn.edu.lucngan.repository.SeasonContentRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SeasonContentServiceTest {
    private final SeasonContentRepository repository = mock(SeasonContentRepository.class);
    private final SiteContentService siteContent = mock(SiteContentService.class);
    private final SeasonContentService seasons = new SeasonContentService(repository, siteContent);

    @Test
    void previewStillWorksBeforeTheEditorMigration() {
        when(siteContent.findPublished(anyCollection())).thenReturn(Map.of("SEASON", SeasonBlock.HERO.sample()));
        when(repository.publishedPhotos()).thenReturn(Optional.empty());

        var page = seasons.publishedPage().orElseThrow();
        assertThat(page.cultivation()).hasSize(3);
        assertThat(page.photos()).hasSize(3);
        assertThat(page.cover().publicUrl()).isEqualTo("/images/vuon-vai.webp");
    }

    @Test
    void databasePageDisplaysPublishedContentAndUsesTheSelectedCover() {
        var edit = new PageContent("Chăm sóc vườn", "Nội dung công bố");
        var cover = new SeasonPhoto(7, "test.jpeg", "image/jpeg", "Ảnh bìa", "Vườn vải",
                null, 0, "PUBLISHED", true, true, false);
        when(siteContent.findPublished(anyCollection()))
                .thenReturn(Map.of("SEASON", SeasonBlock.HERO.sample(), "SEASON_PLANT", edit));
        when(repository.publishedPhotos()).thenReturn(Optional.of(List.of(cover)));

        var page = seasons.publishedPage().orElseThrow();
        assertThat(page.cultivation()).containsExactly(edit);
        assertThat(page.experiences()).isEmpty();
        assertThat(page.cover().publicUrl()).isEqualTo("/mua-vai-chin/anh/7");
        assertThat(page.guide()).isEmpty();
    }

    @Test
    void previewIncludesEveryGuideTopicAndEntry() {
        when(repository.publishedPhotos()).thenReturn(Optional.empty());
        var preview = new SeasonContentService(repository, new PreviewSiteContentService());

        var guide = preview.publishedPage().orElseThrow().guide();

        assertThat(guide).extracting(SeasonGuideSection::topic).containsExactly(SeasonGuideSection.Topic.values());
        assertThat(guide.stream().mapToInt(section -> section.entries().size()).sum()).isEqualTo(28);
    }

    @Test
    void rendersOnlyGuideEntriesReturnedByPublishedContentQuery() {
        var revised = new PageContent("Mùa vụ", "Nội dung đã công bố");
        when(siteContent.findPublished(anyCollection()))
                .thenReturn(Map.of(SeasonBlock.HERO.key(), SeasonBlock.HERO.sample(),
                        SeasonBlock.MAIN_CROP.key(), revised));
        when(repository.publishedPhotos()).thenReturn(Optional.of(List.of()));

        var guide = seasons.publishedPage().orElseThrow().guide();

        assertThat(guide).containsExactly(new SeasonGuideSection(SeasonGuideSection.Topic.TIMING, List.of(revised)));
    }
}
