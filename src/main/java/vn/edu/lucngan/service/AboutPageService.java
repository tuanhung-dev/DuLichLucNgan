package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.AboutSection;
import vn.edu.lucngan.dto.PageContent;

@Service
public class AboutPageService {
    private static final List<String> KEYS = Stream.concat(
            Stream.of(AboutSection.values()).map(AboutSection::key),
            Stream.of("SEASON", "SPECIALTIES")).toList();

    private final SiteContentService siteContent;

    public AboutPageService(SiteContentService siteContent) {
        this.siteContent = siteContent;
    }

    public Optional<View> publishedPage() {
        var published = siteContent.findPublished(KEYS);
        return Optional.ofNullable(published.get(AboutSection.HERO.key())).map(hero -> {
            var stories = AboutSection.stories().stream()
                    .filter(section -> published.containsKey(section.key()))
                    .map(section -> new Story(section, published.get(section.key())))
                    .toList();
            return new View(hero, stories, published.containsKey("SEASON"), published.containsKey("SPECIALTIES"));
        });
    }

    public record View(PageContent hero, List<Story> stories, boolean showSeason, boolean showSpecialties) {}
    public record Story(AboutSection section, PageContent copy) {}
}
