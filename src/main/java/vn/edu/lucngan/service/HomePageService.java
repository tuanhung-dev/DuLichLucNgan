package vn.edu.lucngan.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.HomePage;
import vn.edu.lucngan.dto.PageContent;

@Service
public class HomePageService {
    private static final List<String> CONTENT_KEYS = List.of(
            "HOME", "ABOUT", "SEASON", "SPECIALTIES",
            "HOME_HALF_DAY", "HOME_FULL_DAY", "HOME_GUIDE_ORCHARD", "HOME_GUIDE_GIFTS"
    );

    private final SiteContentService contentService;
    private final SpecialtyCatalog specialties;
    private final DestinationCatalog destinations;
    private final EditorialService editorial;
    private final SeasonVisitService visits;

    public HomePageService(SiteContentService contentService, SpecialtyCatalog specialties,
                           DestinationCatalog destinations, EditorialService editorial,
                           SeasonVisitService visits) {
        this.contentService = contentService;
        this.specialties = specialties;
        this.destinations = destinations;
        this.editorial = editorial;
        this.visits = visits;
    }

    public Optional<HomePage> findPublishedHomePage() {
        var pages = contentService.findPublished(CONTENT_KEYS);
        return Optional.ofNullable(pages.get("HOME")).map(hero -> buildHome(hero, pages));
    }

    private HomePage buildHome(PageContent hero, Map<String, PageContent> pages) {
        var season = pages.get("SEASON");
        var schedule = season == null ? null : visits.publishedSchedule().orElse(null);
        var articles = editorial.featured(Module.ARTICLE);
        return new HomePage(
                hero,
                pages.get("ABOUT"),
                season,
                pages.get("SPECIALTIES"),
                pages.containsKey("SPECIALTIES") ? specialties.featured() : List.of(),
                destinations.featured(),
                publishedInOrder(pages, "HOME_HALF_DAY", "HOME_FULL_DAY"),
                publishedInOrder(pages, "HOME_GUIDE_ORCHARD", "HOME_GUIDE_GIFTS"),
                articles.isEmpty() ? null : articles.get(0),
                articles.stream().skip(1).toList(),
                editorial.featured(Module.GALLERY),
                schedule,
                schedule == null ? "" : visits.scheduleLabel(schedule)
        );
    }

    private static List<PageContent> publishedInOrder(Map<String, PageContent> pages, String... keys) {
        return Stream.of(keys).map(pages::get).filter(Objects::nonNull).toList();
    }
}
