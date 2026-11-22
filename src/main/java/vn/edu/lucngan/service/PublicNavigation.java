package vn.edu.lucngan.service;

import java.util.List;
import org.springframework.stereotype.Component;
import vn.edu.lucngan.dto.HomePage;

@Component
public class PublicNavigation {
    private final SiteContentService content;

    public PublicNavigation(SiteContentService content) {
        this.content = content;
    }

    public Sections sections(HomePage home) {
        if (home != null) {
            return new Sections(true, home.season() != null, home.specialtiesOverview() != null, home.about() != null);
        }
        var published = content.findPublished(List.of("HOME", "SEASON", "SPECIALTIES", "ABOUT"));
        return new Sections(published.containsKey("HOME"), published.containsKey("SEASON"),
                published.containsKey("SPECIALTIES"), published.containsKey("ABOUT"));
    }

    public record Sections(boolean home, boolean season, boolean specialties, boolean about) {}
}
