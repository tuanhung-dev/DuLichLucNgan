package vn.edu.lucngan.service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.dto.SpecialtyCategory;
import vn.edu.lucngan.repository.SpecialtyRepository;

@Service
public class SpecialtyCatalog {
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final List<Specialty> DEMO = SpecialtyReadings.previewProducts();

    public SpecialtyReadings.Edition readingFor(Specialty item) {
        return SpecialtyReadings.forProduct(item);
    }

    private final SpecialtyRepository repository;

    public SpecialtyCatalog(SpecialtyRepository repository) {
        this.repository = repository;
    }

    public List<Specialty> search(String query, Optional<SpecialtyCategory> group) {
        var key = normalize(query);
        return published().stream()
                .filter(item -> group.isEmpty() || item.category() == group.get())
                .filter(item -> matches(item, key))
                .toList();
    }

    public Optional<Specialty> find(String slug) {
        return published().stream().filter(item -> item.slug().equals(slug)).findFirst();
    }

    public List<Specialty> featured() {
        return published().stream().filter(Specialty::featured).limit(4).toList();
    }

    public List<Specialty> related(Specialty center) {
        var sameCategory = published().stream()
                .filter(item -> item.category() == center.category() && !item.slug().equals(center.slug()))
                .limit(3).toList();
        if (!sameCategory.isEmpty()) {
            return sameCategory;
        }
        return published().stream()
                .filter(item -> !item.slug().equals(center.slug()))
                .limit(3).toList();
    }

    public List<Specialty> productsForDestination(String destinationSlug) {
        if (destinationSlug == null || destinationSlug.isBlank()) {
            return List.of();
        }
        return published().stream()
                .filter(item -> destinationSlug.equals(item.effectiveProfile().safeDestinationSlug()))
                .toList();
    }

    private List<Specialty> published() {
        return repository.findPublished().orElseGet(SpecialtyDemo::published);
    }

    static boolean matches(Specialty item, String normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            return true;
        }
        var profile = item.effectiveProfile();
        String searchable = item.title() + " " + item.origin() + " " + item.summary() + " "
                + item.slug().replace('-', ' ') + " "
                + (profile.certification() == null ? "" : profile.certification()) + " "
                + (profile.seasonWindow() == null ? "" : profile.seasonWindow());
        return normalize(searchable).contains(normalizedQuery);
    }

    static String normalize(String text) {
        return MARKS.matcher(Normalizer.normalize(text.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD))
                .replaceAll("").replace('đ', 'd').replaceAll("\\s+", " ");
    }
}
