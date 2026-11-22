package vn.edu.lucngan.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.DestinationTopicPage;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.DestinationTopicCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.FieldHubCatalog;
import vn.edu.lucngan.service.SiteContentService;
import vn.edu.lucngan.service.SpecialtyCatalog;
import vn.edu.lucngan.service.TopicCrossLinkService;
import vn.edu.lucngan.service.TourCatalog;

@Controller
public class DestinationController {
    private static final int PAGE_SIZE = 10;
    private final DestinationCatalog catalog;
    private final SiteContentService content;
    private final TourCatalog tours;
    private final SpecialtyCatalog specialties;
    private final EditorialService editorial;
    private final DestinationTopicCatalog destinationTopics;
    private final TopicCrossLinkService crossLinks;
    private final FieldHubCatalog fieldHubs;
    private final ObjectMapper json;

    public DestinationController(DestinationCatalog catalog, SiteContentService content,
                                 TourCatalog tours, SpecialtyCatalog specialties,
                                 EditorialService editorial, DestinationTopicCatalog destinationTopics,
                                 TopicCrossLinkService crossLinks, FieldHubCatalog fieldHubs, ObjectMapper json) {
        this.catalog = catalog;
        this.content = content;
        this.tours = tours;
        this.specialties = specialties;
        this.editorial = editorial;
        this.destinationTopics = destinationTopics;
        this.crossLinks = crossLinks;
        this.fieldHubs = fieldHubs;
        this.json = json;
    }

    @GetMapping("/dia-diem")
    public String list(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "nhom", defaultValue = "") String group,
                       @RequestParam(name = "trang", defaultValue = "1") int page, Model model) {
        var query = q.strip();
        if (query.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var category = DestinationCategory.fromCode(group);
        var mapPoints = catalog.mapPoints(query, category);
        boolean unfiltered = query.isEmpty() && category.isEmpty();
        List<DestinationTopicPage> topicPages = unfiltered ? destinationTopics.publishedPages() : List.of();
        Map<String, String> topicLinksByKey = new LinkedHashMap<>();
        for (DestinationTopicPage topicPage : topicPages) {
            topicLinksByKey.put(topicPage.topicKey(), topicPage.detailPath());
        }

        model.addAttribute("results", catalog.browse(query, category, page, PAGE_SIZE));
        model.addAttribute("mapPointsCount", mapPoints.size());
        model.addAttribute("mapPinsJson", toPinJson(mapPoints));
        model.addAttribute("query", query);
        model.addAttribute("selectedGroup", category.map(DestinationCategory::code).orElse(""));
        model.addAttribute("categories", DestinationCategory.values());
        model.addAttribute("unfiltered", unfiltered);
        model.addAttribute("topicPages", topicPages);
        model.addAttribute("topicLinksByKey", topicLinksByKey);
        model.addAttribute("destinationArticles", unfiltered ? editorial.articlesForDestinations() : List.of());
        model.addAttribute("fieldHubs", unfiltered ? fieldHubs.allHubs() : List.of());
        return "destinations/index";
    }

    @GetMapping("/dia-diem/chuyen-de")
    public String topicsOverview() {
        return "redirect:/dia-diem#chuyen-de-dia-diem";
    }

    @GetMapping("/dia-diem/chuyen-de/{slug}")
    public String topic(@PathVariable("slug") String slug, Model model) {
        var topicPage = destinationTopics.findPublished(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var linkedDestinations = crossLinks.resolveDestinations(topicPage.destinationSlugs());
        var topicMapPoints = linkedDestinations.stream()
                .filter(place -> place.content().effectiveProfile().hasCoordinates())
                .toList();
        var linkedSpecialties = crossLinks.resolveSpecialties(
                topicPage.specialtySlugs(), content.findPublished("SPECIALTIES").isPresent());
        var linkedArticles = crossLinks.resolveArticles(topicPage.articleSlugs());
        var sources = topicPage.topicInfo()
                .map(DestinationTopicPage.Topic::sources)
                .orElse(List.of());
        var allTopics = destinationTopics.publishedPages();
        var pager = crossLinks.pager(allTopics, topicPage.slug(), DestinationTopicPage::slug);

        model.addAttribute("topicPage", topicPage);
        model.addAttribute("sources", sources);
        model.addAttribute("linkedDestinations", linkedDestinations);
        model.addAttribute("topicMapPointsCount", topicMapPoints.size());
        model.addAttribute("topicMapPinsJson", toPinJson(topicMapPoints));
        model.addAttribute("linkedSpecialties", linkedSpecialties);
        model.addAttribute("linkedArticles", linkedArticles);
        model.addAttribute("allTopics", allTopics);
        model.addAttribute("prevTopic", pager.previous());
        model.addAttribute("nextTopic", pager.next());
        return "destinations/topic";
    }

    @GetMapping("/dia-diem/{slug}")
    public String detail(@PathVariable("slug") String slug, Model model) {
        var detail = catalog.detail(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var place = detail.place();
        var profile = place.content().effectiveProfile();
        var category = place.content().category();
        var hubs = fieldHubs.forDestination(place.slug());
        boolean specialtiesPublished = content.findPublished("SPECIALTIES").isPresent();
        List<Specialty> linkedSpecialties = List.of();
        if (specialtiesPublished) {
            var uniqueSpecialties = new LinkedHashMap<String, Specialty>();
            profile.linkedSpecialtySlugs().stream()
                    .flatMap(itemSlug -> specialties.find(itemSlug).stream())
                    .forEach(item -> uniqueSpecialties.putIfAbsent(item.slug(), item));
            specialties.productsForDestination(place.slug())
                    .forEach(item -> uniqueSpecialties.putIfAbsent(item.slug(), item));
            linkedSpecialties = List.copyOf(uniqueSpecialties.values());
        }

        model.addAttribute("destination", place);
        model.addAttribute("profile", profile);
        model.addAttribute("singleMapPinJson", profile.hasCoordinates() ? toPinJson(List.of(place)) : "[]");
        model.addAttribute("photos", detail.photos());
        model.addAttribute("linkedSpecialties", linkedSpecialties);
        model.addAttribute("destinationHubs", hubs);
        var hubProductSlugs = hubs.stream().map(hub -> hub.primarySpecialtySlug()).filter(Objects::nonNull).distinct().toList();
        model.addAttribute("publishedHubSpecialtySlugs", crossLinks.resolveSpecialties(hubProductSlugs, specialtiesPublished)
                .stream().map(Specialty::slug).toList());
        model.addAttribute("timeSlots", fieldHubs.timeSlotsFor(category));
        model.addAttribute("relatedArticles", editorial.articlesForDestination(place.slug()));
        model.addAttribute("nearbyPlaces", catalog.nearby(place));
        model.addAttribute("hasItineraries", tours.hasPublishedItinerary(slug));
        model.addAttribute("showSeason", category == DestinationCategory.ORCHARD && content.findPublished("SEASON").isPresent());
        model.addAttribute("showSpecialties", category == DestinationCategory.CRAFT && specialtiesPublished);
        return "destinations/detail";
    }

    private String toPinJson(List<Destination> places) {
        var pins = places.stream()
                .filter(place -> place.content().effectiveProfile().hasCoordinates())
                .map(place -> {
                    var info = place.content();
                    var p = info.effectiveProfile();
                    String cover = place.cover() == null ? null : place.cover().publicPath(place.slug());
                    return new MapPin(
                            place.slug(),
                            info.title(),
                            info.area(),
                            info.category().code(),
                            info.category().label(),
                            info.summary(),
                            p.bestSeason(),
                            p.idealHours(),
                            p.distanceFromCenter(),
                            cover,
                            p.latitude(),
                            p.longitude(),
                            "/dia-diem/" + place.slug()
                    );
                })
                .toList();
        try {
            return json.writeValueAsString(pins).replace("</", "<\\/");
        } catch (JsonProcessingException exception) {
            return "[]";
        }
    }

    private record MapPin(
            String slug,
            String title,
            String area,
            String categoryCode,
            String categoryLabel,
            String summary,
            String bestSeason,
            String idealHours,
            String distanceFromCenter,
            String imagePath,
            double lat,
            double lng,
            String url
    ) {}
}
