package vn.edu.lucngan.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.dto.SeasonSchedule;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class HomePageServiceTest {
    private final SiteContentService contentService = mock(SiteContentService.class);
    private final DestinationCatalog destinations = mock(DestinationCatalog.class);
    private final SeasonVisitService visits = mock(SeasonVisitService.class);
    private final EditorialService editorial = mock(EditorialService.class);
    private final HomePageService service = new HomePageService(
            contentService, mock(SpecialtyCatalog.class), destinations,
            editorial, visits);

    @Test
    void buildsHomePageUsingExistingRecordsBeforeNewContentIsSeeded() {
        var hero = new PageContent("Trang chủ", "Mô tả");
        var season = new PageContent("Mùa vải", "Mô tả");
        when(contentService.findPublished(anyCollection())).thenReturn(Map.of("HOME", hero, "SEASON", season));

        var page = service.findPublishedHomePage().orElseThrow();

        assertThat(page.hero()).isEqualTo(hero);
        assertThat(page.season()).isEqualTo(season);
        assertThat(page.seasonSchedule()).isNull();
        assertThat(page.destinations()).isEmpty();
        assertThat(page.itineraries()).isEmpty();
        assertThat(page.travelTips()).isEmpty();
        assertThat(page.leadArticle()).isNull();
        assertThat(page.guideArticles()).isEmpty();
    }

    @Test
    void leadsWithTheFirstSelectedArticleAndShowsEachRemainingArticleOnce() {
        var articles = EditorialDemo.entries(Module.ARTICLE).subList(0, 3);
        when(editorial.featured(Module.ARTICLE)).thenReturn(articles);
        when(contentService.findPublished(anyCollection()))
                .thenReturn(Map.of("HOME", new PageContent("Lục Ngạn", "Mùa vải chín")));

        var page = service.findPublishedHomePage().orElseThrow();

        assertThat(page.leadArticle()).isEqualTo(articles.get(0));
        assertThat(page.guideArticles()).containsExactly(articles.get(1), articles.get(2));
    }

    @Test
    void navigationUsesTheSamePublishedSectionsOnHomeAndInnerPages() {
        var copy = new PageContent("Tiêu đề", "Mô tả");
        when(contentService.findPublished(anyCollection()))
                .thenReturn(Map.of("HOME", copy, "SPECIALTIES", copy));
        var navigation = new PublicNavigation(contentService);
        var page = service.findPublishedHomePage().orElseThrow();

        var expected = new PublicNavigation.Sections(true, false, true, false);
        assertThat(navigation.sections(page)).isEqualTo(expected);
        assertThat(navigation.sections(null)).isEqualTo(expected);
    }

    @Test
    void usesPublishedSeasonScheduleOnlyWhenThereIsAPublicSeasonSection() {
        var home = new PageContent("Trang chủ", "Mô tả");
        when(contentService.findPublished(anyCollection()))
                .thenReturn(Map.of("HOME", home), Map.of("HOME", home, "SEASON", new PageContent("Mùa vải", "Mô tả")));
        assertThat(service.findPublishedHomePage().orElseThrow().seasonSchedule()).isNull();
        verifyNoInteractions(visits);

        var calendar = new SeasonSchedule(LocalDate.of(2030, 6, 1), LocalDate.of(2030, 6, 8), "https://example.org/calendar");
        when(visits.publishedSchedule()).thenReturn(Optional.of(calendar));
        when(visits.scheduleLabel(calendar)).thenReturn("Sắp tới");

        var page = service.findPublishedHomePage().orElseThrow();
        assertThat(page.seasonSchedule()).isEqualTo(calendar);
        assertThat(page.seasonScheduleLabel()).isEqualTo("Sắp tới");
    }

    @Test
    void omitsHomePageWhenHeroIsNotPublished() {
        when(contentService.findPublished(anyCollection()))
                .thenReturn(Map.of("SEASON", new PageContent("Mùa vải", "Mô tả")));

        assertThat(service.findPublishedHomePage()).isEmpty();
    }

    @Test
    void featuredDestinationsComeFromCatalogAndHiddenLegacyCardsStayHidden() {
        var place = DestinationDemo.PLACES.get(0).place();
        var hero = new PageContent("Trang chủ", "Mô tả");
        when(contentService.findPublished(anyCollection()))
                .thenReturn(Map.of("HOME", hero, "HOME_KHUON_THAN", new PageContent("Thẻ cũ", "Bản cũ")));
        when(destinations.featured()).thenReturn(List.of(place), List.of());

        assertThat(service.findPublishedHomePage().orElseThrow().destinations()).containsExactly(place);
        assertThat(service.findPublishedHomePage().orElseThrow().destinations()).isEmpty();
    }
}
