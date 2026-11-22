package vn.edu.lucngan.service;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.CatalogPage;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.repository.TourRepository;

@Service
public class TourCatalog {
    private final TourRepository repository;

    public TourCatalog(TourRepository repository) {
        this.repository = repository;
    }

    public CatalogPage<Tour> browse(String query, String season, String destinationSlug, int page, int size) {
        String search = SpecialtyCatalog.normalize(query);
        var matched = published(destinationSlug).stream()
                .filter(tour -> switch (season) {
                    case "vai" -> tour.content().lycheeOnly();
                    case "quanh-nam" -> !tour.content().lycheeOnly();
                    default -> true;
                })
                .filter(tour -> SpecialtyCatalog.normalize(tour.content().title() + " " + tour.content().summary()
                        + " " + tour.slug().replace('-', ' ')).contains(search))
                .toList();
        return CatalogPage.from(matched, page, size);
    }

    public Optional<Tour.Detail> detail(String slug) {
        if (repository.databaseConfigured()) {
            return repository.available() ? repository.detail(slug) : Optional.empty();
        }
        return TourDemo.TOURS.stream().filter(detail -> detail.tour().slug().equals(slug)).findFirst();
    }

    public Optional<Tour.Photo> publicPhoto(String slug, long photoId) {
        return repository.available() ? repository.publicPhoto(slug, photoId) : Optional.empty();
    }

    public boolean hasPublishedItinerary(String destinationSlug) {
        return !published(destinationSlug).isEmpty();
    }

    public List<Tour> publishedTours() {
        return published("");
    }

    private List<Tour> published(String destinationSlug) {
        if (repository.databaseConfigured()) {
            return repository.available() ? repository.published(destinationSlug) : List.of();
        }
        return TourDemo.TOURS.stream().filter(detail -> destinationSlug.isEmpty() || detail.stops().stream()
                        .anyMatch(stop -> destinationSlug.equals(stop.destinationSlug())))
                .map(Tour.Detail::tour).toList();
    }
}
