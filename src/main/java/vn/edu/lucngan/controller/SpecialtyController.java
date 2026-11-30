package vn.edu.lucngan.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.FieldHub;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.dto.SpecialtyCategory;
import vn.edu.lucngan.dto.SpecialtyPage;
import vn.edu.lucngan.dto.SpecialtyTopicPage;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.FieldHubCatalog;
import vn.edu.lucngan.service.SeasonVisitService;
import vn.edu.lucngan.service.SeoHelper;
import vn.edu.lucngan.service.SiteContentService;
import vn.edu.lucngan.service.SpecialtyCatalog;
import vn.edu.lucngan.service.SpecialtyTopicCatalog;
import vn.edu.lucngan.service.TopicCrossLinkService;
import vn.edu.lucngan.service.TourCatalog;

@Controller
public class SpecialtyController {
    private static final int PAGE_SIZE = 9;
    private final SiteContentService content;
    private final SpecialtyCatalog catalog;
    private final DestinationCatalog destinations;
    private final EditorialService editorial;
    private final TourCatalog tours;
    private final SeasonVisitService visits;
    private final SpecialtyTopicCatalog specialtyTopics;
    private final TopicCrossLinkService crossLinks;
    private final FieldHubCatalog fieldHubs;
    private final ObjectProvider<SeoHelper> seoProvider;

    public SpecialtyController(SiteContentService content, SpecialtyCatalog catalog,
                               DestinationCatalog destinations, EditorialService editorial,
                               TourCatalog tours, SeasonVisitService visits,
                               SpecialtyTopicCatalog specialtyTopics, TopicCrossLinkService crossLinks,
                               FieldHubCatalog fieldHubs) {
        this(content, catalog, destinations, editorial, tours, visits, specialtyTopics, crossLinks, fieldHubs, null);
    }

    @Autowired
    public SpecialtyController(SiteContentService content, SpecialtyCatalog catalog,
                               DestinationCatalog destinations, EditorialService editorial,
                               TourCatalog tours, SeasonVisitService visits,
                               SpecialtyTopicCatalog specialtyTopics, TopicCrossLinkService crossLinks,
                               FieldHubCatalog fieldHubs, ObjectProvider<SeoHelper> seoProvider) {
        this.content = content;
        this.catalog = catalog;
        this.destinations = destinations;
        this.editorial = editorial;
        this.tours = tours;
        this.visits = visits;
        this.specialtyTopics = specialtyTopics;
        this.crossLinks = crossLinks;
        this.fieldHubs = fieldHubs;
        this.seoProvider = seoProvider;
    }

    @GetMapping("/dac-san")
    public String list(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "nhom", defaultValue = "") String group,
                       @RequestParam(name = "trang", defaultValue = "1") int requestedPage,
                       Model model) {
        var query = q.strip();
        if (query.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var category = SpecialtyCategory.fromCode(group);
        var matches = catalog.search(query, category);
        var results = SpecialtyPage.from(matches, requestedPage, PAGE_SIZE);
        boolean unfiltered = query.isEmpty() && category.isEmpty();

        Map<String, Specialty> publishedBySlug = new LinkedHashMap<>();
        if (unfiltered) {
            matches.forEach(item -> publishedBySlug.put(item.slug(), item));
        }
        List<EditorialEntry> specialtyArticles = unfiltered
                ? editorial.articlesForSpecialties()
                : List.of();
        List<SpecialtyTopicPage> topicPages = unfiltered
                ? specialtyTopics.publishedPages()
                : List.of();
        Map<String, String> topicLinksByKey = new LinkedHashMap<>();
        for (SpecialtyTopicPage topicPage : topicPages) {
            topicLinksByKey.put(topicPage.topicKey(), topicPage.detailPath());
        }

        model.addAttribute("page", publishedPage());
        model.addAttribute("items", results.items());
        model.addAttribute("totalItems", results.totalItems());
        model.addAttribute("pageNumber", results.number());
        model.addAttribute("totalPages", results.totalPages());
        model.addAttribute("query", query);
        model.addAttribute("categories", SpecialtyCategory.values());
        model.addAttribute("selectedGroup", category.map(SpecialtyCategory::code).orElse(""));
        model.addAttribute("unfiltered", unfiltered);
        model.addAttribute("showSeason", unfiltered && content.findPublished("SEASON").isPresent());
        model.addAttribute("springSpecialties", unfiltered ? findAll(publishedBySlug, "mat-ong", "xoi-ngu-sac-banh-trung-kien", "mi-chu") : List.<Specialty>of());
        model.addAttribute("summerSpecialties", unfiltered ? findAll(publishedBySlug, "vai-chin-som", "vai-thieu") : List.<Specialty>of());
        model.addAttribute("autumnSpecialties", unfiltered ? findAll(publishedBySlug, "mi-chu", "buoi-ngot-luc-ngan", "vai-thieu-say-kho") : List.<Specialty>of());
        model.addAttribute("winterSpecialties", unfiltered ? findAll(publishedBySlug, "cam-luc-ngan", "buoi-ngot-luc-ngan", "ruou-men-la-kien-thanh") : List.<Specialty>of());
        model.addAttribute("specialtyArticles", specialtyArticles);
        model.addAttribute("topicPages", topicPages);
        model.addAttribute("topicLinksByKey", topicLinksByKey);
        model.addAttribute("featuredReadings", unfiltered && results.number() == 1
                ? matches.stream()
                        .filter(item -> catalog.readingFor(item) != null).toList()
                : List.<Specialty>of());
        var publishedSpecialtySlugs = publishedBySlug.keySet();
        var hubs = unfiltered
                ? fieldHubs.allHubs().stream()
                        .filter(hub -> hub.primarySpecialtySlug() != null
                                && publishedSpecialtySlugs.contains(hub.primarySpecialtySlug()))
                        .toList()
                : List.<FieldHub>of();
        model.addAttribute("fieldHubs", hubs);
        model.addAttribute("publishedSpecialtySlugs", publishedSpecialtySlugs);
        model.addAttribute("publishedDestinationSlugs", hubs.isEmpty() ? Set.of() : crossLinks.publishedDestinationSlugs());
        return "specialties/index";
    }

    @GetMapping("/dac-san/chuyen-de")
    public String topicsOverview() {
        publishedPage();
        return "redirect:/dac-san#chuyen-de-dac-san";
    }

    @GetMapping("/dac-san/chuyen-de/{slug}")
    public String topic(@PathVariable("slug") String slug, Model model) {
        publishedPage();
        var topicPage = specialtyTopics.findPublished(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var linkedSpecialties = crossLinks.resolveSpecialties(topicPage.specialtySlugs(), true);
        int currentMonth = visits.today().getMonthValue();
        var inSeasonSpecialties = linkedSpecialties.stream()
                .filter(item -> item.effectiveProfile().isMonthActive(currentMonth))
                .toList();
        var sources = topicPage.topicInfo()
                .map(SpecialtyTopicPage.Topic::sources)
                .orElse(List.of());
        var allTopics = specialtyTopics.publishedPages();
        var pager = crossLinks.pager(allTopics, topicPage.slug(), SpecialtyTopicPage::slug);

        model.addAttribute("topicPage", topicPage);
        model.addAttribute("sources", sources);
        model.addAttribute("currentMonth", currentMonth);
        model.addAttribute("inSeasonSpecialties", inSeasonSpecialties);
        model.addAttribute("linkedDestinations", crossLinks.resolveDestinations(topicPage.destinationSlugs()));
        model.addAttribute("linkedSpecialties", linkedSpecialties);
        model.addAttribute("linkedArticles", crossLinks.resolveArticles(topicPage.articleSlugs()));
        model.addAttribute("allTopics", allTopics);
        model.addAttribute("prevTopic", pager.previous());
        model.addAttribute("nextTopic", pager.next());
        return "specialties/topic";
    }

    @GetMapping("/dac-san/{slug}")
    public String detail(@PathVariable("slug") String slug, HttpServletRequest request, Model model) {
        publishedPage();
        var item = catalog.find(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var related = catalog.related(item);

        var placeMap = new LinkedHashMap<String, Destination>();
        var primarySlug = item.effectiveProfile().safeDestinationSlug();
        Destination primaryDestination = null;
        if (primarySlug != null) {
            primaryDestination = destinations.detail(primarySlug).map(Destination.Detail::place).orElse(null);
            if (primaryDestination != null) {
                placeMap.put(primaryDestination.slug(), primaryDestination);
            }
        }
        for (var place : destinations.placesForSpecialty(item.slug())) {
            placeMap.putIfAbsent(place.slug(), place);
        }

        var extraDestinations = placeMap.values().stream()
                .filter(place -> primarySlug == null || !place.slug().equals(primarySlug))
                .limit(3)
                .toList();
        var relatedTourPlace = placeMap.values().stream()
                .filter(place -> tours.hasPublishedItinerary(place.slug()))
                .findFirst()
                .orElse(null);
        var hubs = fieldHubs.forSpecialty(item.slug());

        model.addAttribute("item", item);
        model.addAttribute("profile", item.effectiveProfile());
        model.addAttribute("readingEdition", catalog.readingFor(item));
        model.addAttribute("inSeasonNow", item.effectiveProfile().isMonthActive(visits.today().getMonthValue()));
        model.addAttribute("specialtyHubs", hubs);
        model.addAttribute("publishedDestinationSlugs", hubs.isEmpty() ? Set.of() : crossLinks.publishedDestinationSlugs());
        model.addAttribute("showSeason", content.findPublished("SEASON").isPresent());
        model.addAttribute("priceAndQualityNote", fieldHubs.priceAndQualityNoteFor(item));
        model.addAttribute("related", related);
        model.addAttribute("sameCategoryRelated", related.stream().anyMatch(other -> other.category() == item.category()));
        model.addAttribute("relatedDestination", primaryDestination);
        model.addAttribute("extraDestinations", extraDestinations);
        model.addAttribute("relatedArticles", editorial.articlesForSpecialty(item.slug()));
        model.addAttribute("readingTopics", specialtyTopics.readingFor(item.slug()));
        model.addAttribute("relatedTourPlace", relatedTourPlace);
        if (item.imagePath() != null) {
            model.addAttribute("seoImage", item.imagePath());
        }
        model.addAttribute("seoType", "article");
        var seo = seoProvider == null ? null : seoProvider.getIfAvailable();
        if (seo != null) {
            model.addAttribute("structuredDataJson",
                    seo.specialtyJsonLd(SeoHelper.baseUrl(request), item, item.imagePath()));
        }
        return "specialties/detail";
    }

    private List<Specialty> findAll(Map<String, Specialty> products, String... slugs) {
        return Stream.of(slugs)
                .map(products::get)
                .filter(Objects::nonNull)
                .toList();
    }

    private PageContent publishedPage() {
        return content.findPublished("SPECIALTIES")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
