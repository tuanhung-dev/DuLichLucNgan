package vn.edu.lucngan.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.repository.SpecialtyRepository;

class SpecialtyReadingsTest {
    @Test
    void attachesSourcesOnlyToTheCorrespondingPublishedText() {
        var noodle = SpecialtyReadings.previewProducts().stream()
                .filter(item -> item.slug().equals("mi-chu")).findFirst().orElseThrow();
        var catalog = new SpecialtyCatalog(new SpecialtyRepository(null) {
            @Override public Optional<List<Specialty>> findPublished() {
                return Optional.of(List.of(noodle));
            }
        });

        var edition = catalog.readingFor(catalog.find("mi-chu").orElseThrow());
        assertEquals(noodle.readingParagraphs().size(), edition.chapters().size());
        assertNotNull(edition.sourceFor(edition.chapters().get(0)));
        assertEquals(Optional.empty(), catalog.find("vai-thieu"));

        var custom = new Specialty(noodle.slug(), noodle.title(), noodle.category(), noodle.origin(),
                noodle.summary(), "Câu chuyện riêng của người làm mì.", null, null, null, null, null, null, false);
        assertEquals(List.of("Câu chuyện riêng của người làm mì."), custom.readingParagraphs());
        assertNull(catalog.readingFor(custom));
    }
}
