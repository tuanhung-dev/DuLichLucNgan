package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.repository.DestinationRepository;

@Service
public class DestinationCatalog {
    private static final int FEATURED_LIMIT = 3;
    private static final int NEARBY_LIMIT = 3;
    private final DestinationRepository repository;

    public DestinationCatalog(DestinationRepository repository) {
        this.repository = repository;
    }

    public CatalogPage<Destination> browse(String query, Optional<DestinationCategory> category, int page, int size) {
        var normalized = SpecialtyCatalog.normalize(query);
        if (repository.databaseConfigured()) {
            return repository.available() ? repository.browse(normalized, category, page, size)
                    : CatalogPage.from(List.of(), page, size);
        }
        var results = DestinationDemo.PLACES.stream().map(Destination.Detail::place)
                .filter(place -> category.isEmpty() || place.content().category() == category.get())
                .filter(place -> searchText(place.slug(), place.content()).contains(normalized)).toList();
        return CatalogPage.from(results, page, size);
    }

    public List<Destination> mapPoints(String query, Optional<DestinationCategory> category) {
        var normalized = SpecialtyCatalog.normalize(query);
        List<Destination> matches;
        if (repository.databaseConfigured()) {
            matches = repository.available() ? repository.mapPoints(normalized, category) : List.of();
        } else {
            matches = DestinationDemo.PLACES.stream().map(Destination.Detail::place)
                    .filter(place -> category.isEmpty() || place.content().category() == category.get())
                    .filter(place -> searchText(place.slug(), place.content()).contains(normalized))
                    .toList();
        }
        return matches.stream()
                .filter(place -> place.content().effectiveProfile().hasCoordinates())
                .toList();
    }

    public Optional<Destination.Detail> detail(String slug) {
        if (repository.databaseConfigured()) {
            return repository.available() ? repository.detail(slug) : Optional.empty();
        }
        return DestinationDemo.PLACES.stream().filter(item -> item.place().slug().equals(slug)).findFirst();
    }

    public List<Destination> featured() {
        if (repository.databaseConfigured()) {
            return repository.available() ? repository.featured(FEATURED_LIMIT) : List.of();
        }
        return DestinationDemo.PLACES.stream().map(Destination.Detail::place)
                .filter(item -> item.content().featured()).limit(FEATURED_LIMIT).toList();
    }

    public List<Destination> nearby(Destination current) {
        if (repository.databaseConfigured()) {
            return repository.available() ? repository.nearby(current.id(), NEARBY_LIMIT) : List.of();
        }
        var sameCategory = DestinationDemo.PLACES.stream().map(Destination.Detail::place)
                .filter(place -> place.id() != current.id()
                        && place.content().category() == current.content().category())
                .limit(NEARBY_LIMIT).toList();
        if (sameCategory.size() >= NEARBY_LIMIT) {
            return sameCategory;
        }
        var result = new java.util.ArrayList<>(sameCategory);
        DestinationDemo.PLACES.stream().map(Destination.Detail::place)
                .filter(place -> place.id() != current.id()
                        && result.stream().noneMatch(added -> added.id() == place.id()))
                .limit(NEARBY_LIMIT - result.size())
                .forEach(result::add);
        return List.copyOf(result);
    }

    public List<Destination> placesForSpecialty(String specialtySlug) {
        if (specialtySlug == null || specialtySlug.isBlank()) {
            return List.of();
        }
        return browse("", Optional.empty(), 1, 50).items().stream()
                .filter(place -> place.content().effectiveProfile().linkedSpecialtySlugs().contains(specialtySlug))
                .toList();
    }

    public Optional<Destination.Photo> publicPhoto(String slug, long photoId) {
        return repository.available() ? repository.publicPhoto(slug, photoId) : Optional.empty();
    }

    public List<Destination.Reference> references() {
        if (repository.databaseConfigured()) {
            return repository.available() ? repository.references() : List.of();
        }
        return DestinationDemo.PLACES.stream().map(Destination.Detail::place)
                .map(place -> new Destination.Reference(place.id(), place.slug(), place.content().title())).toList();
    }

    public Optional<Destination.Reference> referenceForBooking(String slug) {
        return repository.available() ? repository.referenceForBooking(slug) : Optional.empty();
    }

    static String searchText(String slug, Destination.Content place) {
        return SpecialtyCatalog.normalize(place.title() + " " + place.area() + " " + place.summary()
                + " " + slug.replace('-', ' '));
    }
}
