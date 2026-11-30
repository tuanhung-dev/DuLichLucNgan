package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.Specialty;

/**
 * Resolves cross-linked destinations, specialties, articles, and prev/next topic paging.
 */
@Component
public class TopicCrossLinkService {
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final EditorialService editorial;

    public TopicCrossLinkService(DestinationCatalog destinations, SpecialtyCatalog specialties,
                                 EditorialService editorial) {
        this.destinations = destinations;
        this.specialties = specialties;
        this.editorial = editorial;
    }

    public List<Destination> resolveDestinations(List<String> slugs) {
        return slugs.stream()
                .flatMap(slug -> destinations.detail(slug).stream())
                .map(Destination.Detail::place)
                .toList();
    }

    public Set<String> publishedDestinationSlugs() {
        return destinations.references().stream()
                .map(Destination.Reference::slug)
                .collect(Collectors.toUnmodifiableSet());
    }

    public Set<String> publishedSpecialtySlugs(boolean published) {
        if (!published) {
            return Set.of();
        }
        return specialties.search("", Optional.empty()).stream()
                .map(Specialty::slug)
                .collect(Collectors.toUnmodifiableSet());
    }

    public List<Specialty> resolveSpecialties(List<String> slugs, boolean published) {
        if (!published) {
            return List.of();
        }
        return slugs.stream()
                .flatMap(slug -> specialties.find(slug).stream())
                .toList();
    }

    public List<EditorialEntry> resolveArticles(List<String> slugs) {
        return slugs.stream()
                .flatMap(slug -> editorial.article(slug).stream())
                .toList();
    }

    public <T> Pager<T> pager(List<T> items, String currentSlug, Function<T, String> slugExtractor) {
        int currentIndex = -1;
        for (int i = 0; i < items.size(); i++) {
            if (slugExtractor.apply(items.get(i)).equals(currentSlug)) {
                currentIndex = i;
                break;
            }
        }
        T prev = currentIndex > 0 ? items.get(currentIndex - 1) : null;
        T next = currentIndex >= 0 && currentIndex + 1 < items.size() ? items.get(currentIndex + 1) : null;
        return new Pager<>(prev, next);
    }

    public record Pager<T>(T previous, T next) {}
}
