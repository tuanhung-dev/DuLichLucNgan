package vn.edu.lucngan.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.SiteContentService;
import vn.edu.lucngan.service.SpecialtyCatalog;
import vn.edu.lucngan.service.TourCatalog;

@RestController
public class QuickSearchController {
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final TourCatalog tours;
    private final EditorialService editorial;
    private final SiteContentService siteContent;

    public QuickSearchController(DestinationCatalog destinations,
                                 SpecialtyCatalog specialties,
                                 TourCatalog tours,
                                 EditorialService editorial,
                                 SiteContentService siteContent) {
        this.destinations = destinations;
        this.specialties = specialties;
        this.tours = tours;
        this.editorial = editorial;
        this.siteContent = siteContent;
    }

    @GetMapping(value = "/tim-kiem-nhanh", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<SearchItem>> searchIndex() {
        List<SearchItem> items = new ArrayList<>();

        if (siteContent.findPublished("SEASON").isPresent()) {
            items.add(new SearchItem(
                    "season",
                    "Mùa vụ",
                    "Mùa vải chín Lục Ngạn",
                    "Lịch mùa vải, kinh nghiệm ghé vườn & tư vấn trực tiếp",
                    "/mua-vai-chin",
                    "/images/vuon-vai.webp"));
        }

        for (var place : destinations.browse("", Optional.empty(), 1, 50).items()) {
            var cover = place.cover();
            String img = cover != null ? cover.publicPath(place.slug()) : "/images/ho-cam-son.webp";
            items.add(new SearchItem(
                    "destination",
                    "Địa điểm",
                    place.content().title(),
                    place.content().category().label() + " · " + place.content().area(),
                    "/dia-diem/" + place.slug(),
                    img));
        }

        if (siteContent.findPublished("SPECIALTIES").isPresent()) {
            for (var spec : specialties.search("", Optional.empty())) {
                String img = spec.imagePath() != null ? spec.imagePath() : "/images/ro-vai.webp";
                items.add(new SearchItem(
                        "specialty",
                        "Đặc sản",
                        spec.title(),
                        spec.category().label() + " · " + spec.origin(),
                        "/dac-san/" + spec.slug(),
                        img));
            }
        }

        for (var tour : tours.publishedTours()) {
            var cover = tour.cover();
            String img = cover != null ? cover.publicPath(tour.slug()) : "/images/tour-vuon-vai.webp";
            items.add(new SearchItem(
                    "tour",
                    "Hành trình",
                    tour.content().title(),
                    tour.content().durationLabel() + " · " + tour.content().groupLabel(),
                    "/tour/" + tour.slug(),
                    img));
        }

        for (var article : editorial.publishedEntries(Module.ARTICLE)) {
            String img = article.publicImage() != null ? article.publicImage() : "/images/du-khach-vuon-vai.webp";
            items.add(new SearchItem(
                    "article",
                    "Cẩm nang",
                    article.content().title(),
                    article.content().topic().label(),
                    article.detailPath(),
                    img));
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(java.time.Duration.ofMinutes(5)).cachePublic())
                .body(items);
    }

    public record SearchItem(
            String type,
            String badge,
            String title,
            String meta,
            String url,
            String image
    ) {}
}
