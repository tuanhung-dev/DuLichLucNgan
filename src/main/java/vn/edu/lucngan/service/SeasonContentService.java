package vn.edu.lucngan.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.PageContent;
import vn.edu.lucngan.dto.SeasonBlock;
import vn.edu.lucngan.dto.SeasonGuideSection;
import vn.edu.lucngan.dto.SeasonPage;
import vn.edu.lucngan.dto.SeasonPhoto;
import vn.edu.lucngan.repository.SeasonContentRepository;

@Service
public class SeasonContentService {
    private static final List<String> KEYS = Stream.concat(Arrays.stream(SeasonBlock.values()).map(SeasonBlock::key),
            Stream.of("SPECIALTIES")).toList();
    private static final List<SeasonPhoto> SAMPLE_IMAGES = List.of(
            samplePhoto("vuon-vai.webp", "Vườn vải vào mùa quả chín", "Chùm vải đỏ trên cây", true),
            samplePhoto("thu-hoach-vai.webp", "Thu hoạch vải ở vườn", "Người làm vườn đang cắt chùm vải", false),
            samplePhoto("ro-vai.webp", "Vải tươi vừa hái", "Rổ vải với vài quả đã bóc vỏ", false));
    private final SeasonContentRepository repository;
    private final SiteContentService siteContent;

    public SeasonContentService(SeasonContentRepository repository, SiteContentService siteContent) {
        this.repository = repository;
        this.siteContent = siteContent;
    }

    public Optional<SeasonPage> publishedPage() {
        var copy = siteContent.findPublished(KEYS);
        var intro = copy.get(SeasonBlock.HERO.key());
        if (intro == null) {
            return Optional.empty();
        }

        var databasePhotos = repository.publishedPhotos();
        boolean useSamples = databasePhotos.isEmpty();
        var photos = databasePhotos.orElse(SAMPLE_IMAGES);
        var cover = photos.stream().filter(SeasonPhoto::cover).findFirst()
                .orElseGet(() -> photos.isEmpty() ? null : photos.get(0));
        return Optional.of(new SeasonPage(intro,
                blocks(copy, useSamples, SeasonBlock.PLANT, SeasonBlock.FRUIT, SeasonBlock.HARVEST),
                blocks(copy, useSamples, SeasonBlock.PICK, SeasonBlock.PHOTO, SeasonBlock.TASTE),
                blocks(copy, useSamples, SeasonBlock.PREPARE, SeasonBlock.VISIT, SeasonBlock.FINISH),
                cover, photos, copy.containsKey("SPECIALTIES"), guide(copy)));
    }

    private static List<SeasonGuideSection> guide(Map<String, PageContent> copy) {
        return Arrays.stream(SeasonGuideSection.Topic.values())
                .map(topic -> new SeasonGuideSection(topic, topic.blocks().stream()
                        .map(block -> copy.get(block.key()))
                        .filter(Objects::nonNull)
                        .toList()))
                .filter(section -> !section.entries().isEmpty())
                .toList();
    }

    private static List<PageContent> blocks(Map<String, PageContent> copy, boolean fallback, SeasonBlock... blocks) {
        return Arrays.stream(blocks)
                .map(block -> fallback ? copy.getOrDefault(block.key(), block.sample()) : copy.get(block.key()))
                .filter(Objects::nonNull).toList();
    }

    private static SeasonPhoto samplePhoto(String name, String caption, String alt, boolean cover) {
        return new SeasonPhoto(0, name, "image/webp", caption, alt, null, 0, "PUBLISHED", false, cover, true);
    }
}
