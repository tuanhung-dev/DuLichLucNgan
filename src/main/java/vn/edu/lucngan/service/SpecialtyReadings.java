package vn.edu.lucngan.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import vn.edu.lucngan.dto.Specialty;

/** Editorial headings and references for the corresponding published text. */
public final class SpecialtyReadings {
    private static final Map<String, Edition> EDITIONS = loadEditions();

    private SpecialtyReadings() {}

    public record Source(String publisher, String title, String url) {}
    public record Chapter(String anchor, String title, Integer sourceIndex) {}
    public record Edition(Specialty item, String question, List<Chapter> chapters, List<Source> sources) {
        public Source sourceFor(Chapter chapter) {
            return chapter.sourceIndex() == null ? null : sources.get(chapter.sourceIndex());
        }

        public List<Source> extraSources(String originalSource) {
            return sources.stream()
                    .filter(source -> !source.url().equals(originalSource))
                    .toList();
        }
    }

    static List<Specialty> previewProducts() {
        return EDITIONS.values().stream().map(Edition::item).toList();
    }

    static Edition forProduct(Specialty item) {
        var edition = EDITIONS.get(item.slug());
        if (edition == null || !edition.item().title().equals(item.title())
                || edition.item().category() != item.category()
                || !edition.item().readingParagraphs().equals(item.readingParagraphs())) {
            return null;
        }
        return edition;
    }

    private static Map<String, Edition> loadEditions() {
        try (var stream = SpecialtyReadings.class.getResourceAsStream("/content/specialty-readings.json")) {
            if (stream == null) {
                throw new IllegalStateException("Thiếu tập tin bài đọc đặc sản.");
            }
            List<Edition> rows = new ObjectMapper().readValue(stream, new TypeReference<>() {});
            Map<String, Edition> editions = new LinkedHashMap<>();
            for (var row : rows) {
                if (row.chapters().size() != row.item().readingParagraphs().size()
                        || row.sources().stream().anyMatch(source -> Specialty.httpsUrl(source.url()) == null)
                        || row.chapters().stream().anyMatch(chapter -> chapter.sourceIndex() != null
                                && (chapter.sourceIndex() < 0 || chapter.sourceIndex() >= row.sources().size()))
                        || editions.putIfAbsent(row.item().slug(), row) != null) {
                    throw new IllegalStateException("Bài đọc đặc sản không hợp lệ: " + row.item().slug());
                }
            }
            return Collections.unmodifiableMap(editions);
        } catch (IOException error) {
            throw new IllegalStateException("Không đọc được nội dung đặc sản.", error);
        }
    }
}
