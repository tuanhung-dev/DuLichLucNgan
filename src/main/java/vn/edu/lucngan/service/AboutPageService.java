package vn.edu.lucngan.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.AboutSection;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.EditorialEntry.Topic;
import vn.edu.lucngan.dto.PageContent;

@Service
public class AboutPageService {
    private static final List<String> KEYS = Stream.concat(
            Stream.of(AboutSection.values()).map(AboutSection::key),
            Stream.of("SEASON", "SPECIALTIES")).toList();

    private final SiteContentService siteContent;
    private final TopicCrossLinkService crossLinks;
    private final EditorialService editorial;

    public AboutPageService(SiteContentService siteContent, TopicCrossLinkService crossLinks,
                            EditorialService editorial) {
        this.siteContent = siteContent;
        this.crossLinks = crossLinks;
        this.editorial = editorial;
    }

    public Optional<View> publishedPage() {
        var published = siteContent.findPublished(KEYS);
        boolean showSeason = published.containsKey("SEASON");
        boolean showSpecialties = published.containsKey("SPECIALTIES");
        boolean showDestinations = !crossLinks.publishedDestinationSlugs().isEmpty();
        boolean showArticles = !editorial.topics(Module.ARTICLE).isEmpty();
        boolean showGallery = !editorial.topics(Module.GALLERY).isEmpty();
        return Optional.ofNullable(published.get(AboutSection.HERO.key())).map(hero -> {
            var stories = AboutSection.stories().stream()
                    .filter(section -> published.containsKey(section.key()))
                    .map(section -> new Story(section, published.get(section.key()),
                            linksFor(section, showSeason, showSpecialties)))
                    .toList();
            return new View(hero, stories, showSeason, showSpecialties, showDestinations, showArticles, showGallery);
        });
    }

    private List<Link> linksFor(AboutSection section, boolean showSeason, boolean showSpecialties) {
        var links = new ArrayList<Link>();
        switch (section) {
            case LANDSCAPE -> {
                addDestinations(links, List.of("ho-khuon-than", "ho-cam-son"));
                addArticles(links, List.of("tu-vuon-vai-den-ho-khuon-than"));
                addGalleryTopic(links, Topic.LANDSCAPE, "Bộ ảnh phong cảnh");
            }
            case CULTURE -> {
                addDestinations(links, List.of("lang-nghe-mi-chu", "den-ha-hong-giang"));
                addSpecialties(links, List.of("mi-chu"), showSpecialties);
                addArticles(links, List.of("ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon"));
                addGalleryTopic(links, Topic.SPECIALTY, "Bộ ảnh đặc sản & làng nghề");
            }
            case LYCHEE -> {
                if (showSeason) {
                    links.add(new Link("Trang Mùa vải chín", "/mua-vai-chin"));
                }
                addDestinations(links, List.of("vuon-vai-luc-ngan"));
                addSpecialties(links, List.of("vai-thieu"), showSpecialties);
                addArticles(links, List.of("hanh-trinh-chi-dan-dia-ly-vai-thieu-luc-ngan"));
                addGalleryTopic(links, Topic.SEASON, "Bộ ảnh mùa vải chín");
            }
            default -> {}
        }
        return List.copyOf(links);
    }

    private void addDestinations(List<Link> target, List<String> slugs) {
        crossLinks.resolveDestinations(slugs).forEach(place ->
                target.add(new Link(place.content().title(), "/dia-diem/" + place.slug())));
    }

    private void addSpecialties(List<Link> target, List<String> slugs, boolean published) {
        crossLinks.resolveSpecialties(slugs, published).forEach(item ->
                target.add(new Link(item.title(), "/dac-san/" + item.slug())));
    }

    private void addArticles(List<Link> target, List<String> slugs) {
        crossLinks.resolveArticles(slugs).forEach(article ->
                target.add(new Link(article.content().title(), article.detailPath())));
    }

    private void addGalleryTopic(List<Link> target, Topic topic, String label) {
        if (editorial.browse(Module.GALLERY, "", topic, 1).totalItems() > 0) {
            target.add(new Link(label, "/thu-vien?chu-de=" + topic.key()));
        }
    }

    public record Link(String title, String path) {}
    public record View(PageContent hero, List<Story> stories, boolean showSeason, boolean showSpecialties,
                       boolean showDestinations, boolean showArticles, boolean showGallery) {}
    public record Story(AboutSection section, PageContent copy, List<Link> links) {}
}
