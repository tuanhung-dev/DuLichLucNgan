package vn.edu.lucngan.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.service.ArticleTopicCatalog;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.DestinationTopicCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.HomeTopicCatalog;
import vn.edu.lucngan.service.SeasonTopicCatalog;
import vn.edu.lucngan.service.SeoHelper;
import vn.edu.lucngan.service.SpecialtyCatalog;
import vn.edu.lucngan.service.SpecialtyTopicCatalog;
import vn.edu.lucngan.service.TourCatalog;

@RestController
public class SeoController {
    private final TourCatalog tours;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final EditorialService editorial;
    private final HomeTopicCatalog homeTopics;
    private final DestinationTopicCatalog destinationTopics;
    private final SpecialtyTopicCatalog specialtyTopics;
    private final ArticleTopicCatalog articleTopics;
    private final SeasonTopicCatalog seasonTopics;

    public SeoController(TourCatalog tours,
                         DestinationCatalog destinations,
                         SpecialtyCatalog specialties,
                         EditorialService editorial,
                         HomeTopicCatalog homeTopics,
                         DestinationTopicCatalog destinationTopics,
                         SpecialtyTopicCatalog specialtyTopics,
                         ArticleTopicCatalog articleTopics,
                         SeasonTopicCatalog seasonTopics) {
        this.tours = tours;
        this.destinations = destinations;
        this.specialties = specialties;
        this.editorial = editorial;
        this.homeTopics = homeTopics;
        this.destinationTopics = destinationTopics;
        this.specialtyTopics = specialtyTopics;
        this.articleTopics = articleTopics;
        this.seasonTopics = seasonTopics;
    }

    @GetMapping(value = "/robots.txt", produces = "text/plain; charset=UTF-8")
    public ResponseEntity<String> robots(HttpServletRequest request) {
        String base = SeoHelper.baseUrl(request);
        String body = """
                User-agent: *
                Allow: /
                Disallow: /admin/
                Disallow: /tai-khoan/
                Disallow: /dang-ky-tham-quan/da-gui
                Sitemap: %s/sitemap.xml
                """.formatted(base);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/plain; charset=UTF-8"))
                .body(body);
    }

    @GetMapping(value = "/sitemap.xml", produces = "application/xml; charset=UTF-8")
    public ResponseEntity<String> sitemap(HttpServletRequest request) {
        String base = SeoHelper.baseUrl(request);
        Set<UrlEntry> urls = new LinkedHashSet<>();
        urls.add(new UrlEntry("/", "1.0"));
        urls.add(new UrlEntry("/mua-vai-chin", "0.9"));
        urls.add(new UrlEntry("/dac-san", "0.9"));
        urls.add(new UrlEntry("/dia-diem", "0.9"));
        urls.add(new UrlEntry("/tour", "0.9"));
        urls.add(new UrlEntry("/dat-tour", "0.8"));
        urls.add(new UrlEntry("/bai-viet", "0.8"));
        urls.add(new UrlEntry("/thu-vien", "0.7"));
        urls.add(new UrlEntry("/gioi-thieu", "0.7"));
        urls.add(new UrlEntry("/lien-he", "0.6"));

        tours.publishedTours().forEach(t -> urls.add(new UrlEntry("/tour/" + t.slug(), "0.85")));
        destinations.browse("", Optional.empty(), 1, 100).items()
                .forEach(d -> urls.add(new UrlEntry("/dia-diem/" + d.slug(), "0.85")));
        specialties.search("", Optional.empty())
                .forEach(s -> urls.add(new UrlEntry("/dac-san/" + s.slug(), "0.85")));
        editorial.publishedEntries(Module.ARTICLE)
                .forEach(a -> urls.add(new UrlEntry(a.detailPath(), "0.8")));
        homeTopics.publishedPages().forEach(p -> urls.add(new UrlEntry(p.detailPath(), "0.75")));
        destinationTopics.publishedPages().forEach(p -> urls.add(new UrlEntry(p.detailPath(), "0.75")));
        specialtyTopics.publishedPages().forEach(p -> urls.add(new UrlEntry(p.detailPath(), "0.75")));
        articleTopics.publishedPages().forEach(p -> urls.add(new UrlEntry(p.detailPath(), "0.75")));
        seasonTopics.publishedPages().forEach(p -> urls.add(new UrlEntry(p.detailPath(), "0.75")));

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (UrlEntry entry : urls) {
            xml.append("  <url><loc>")
                    .append(escapeXml(SeoHelper.absoluteUrl(base, entry.path())))
                    .append("</loc><priority>")
                    .append(entry.priority())
                    .append("</priority></url>\n");
        }
        xml.append("</urlset>\n");
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/xml; charset=UTF-8"))
                .body(xml.toString());
    }

    private static String escapeXml(String input) {
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private record UrlEntry(String path, String priority) {}
}
