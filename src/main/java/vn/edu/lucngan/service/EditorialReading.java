package vn.edu.lucngan.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.EditorialEntry.Topic;
import vn.edu.lucngan.dto.SeasonBlock;
import vn.edu.lucngan.dto.Specialty;

@Service
public class EditorialReading {
    private static final Source COMMUNITY = new Source("Thông tin du lịch Bắc Ninh về các tuyến trải nghiệm",
            "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/dac-sac-du-lich-cong-dong-trai-nghiem-huyen-luc-ngan-770.html");
    private static final Map<String, Guide> GUIDES = Map.ofEntries(
            Map.entry("chuan-bi-chuyen-tham-vuon-vai", new Guide(List.of("vuon-vai-luc-ngan"), List.of("vai-thieu", "vai-chin-som"), Topic.SEASON, null)),
            Map.entry("chuan-bi-cho-chuyen-di-trong-ngay", new Guide(List.of("ho-khuon-than", "den-ha-hong-giang"), List.of(), Topic.LANDSCAPE, null)),
            Map.entry("chon-dac-san-lam-qua", new Guide(List.of("lang-nghe-mi-chu"), List.of("vai-thieu", "mi-chu", "mat-ong", "cam-luc-ngan"), Topic.SPECIALTY, null)),
            Map.entry("doc-lich-mua-vai-luc-ngan", new Guide(List.of("vuon-vai-luc-ngan"), List.of("vai-chin-som", "vai-thieu"), Topic.SEASON,
                    new Source("Thông tin du lịch Bắc Ninh về mùa thu hoạch",
                            "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-ninh/du-lich-huyen-luc-ngan-tiem-nang-va-dinh-huong-phat-trien-986.html"))),
            Map.entry("tu-vuon-vai-den-ho-khuon-than", new Guide(List.of("vuon-vai-luc-ngan", "ho-khuon-than"), List.of("vai-thieu", "mat-ong"), Topic.LANDSCAPE, COMMUNITY)),
            Map.entry("ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon", new Guide(List.of("lang-nghe-mi-chu", "chua-am-vai"), List.of("mi-chu"), Topic.SPECIALTY, COMMUNITY)),
            Map.entry("mot-buoi-theo-nhip-thu-hoach-vai", new Guide(List.of("vuon-vai-luc-ngan"), List.of("vai-thieu"), Topic.SEASON,
                    new Source("Thông tin du lịch Bắc Ninh về trải nghiệm hái vải",
                            "https://dulichbacninh.gov.vn/kham-pha/vung-dat-con-nguoi-bac-giang/ve-luc-ngan-hai-vai-thieu-775.html"))),
            Map.entry("nhin-lai-quang-ba-mua-vai-2026", new Guide(List.of("sinh-thai-bau-tien", "vuon-vai-luc-ngan"), List.of("vai-thieu", "vai-thieu-say-kho"), Topic.SEASON,
                    new Source("Sở Văn hóa, Thể thao và Du lịch Bắc Ninh về hội nghị tại Bầu Tiên",
                            "https://svhttdl.bacninh.gov.vn/news/-/details/188850/hiep-hoi-du-lich-tinh-bac-ninh-to-chuc-hoi-nghi-ket-noi-xuc-tien-quang-ba-du-lich-mua-vai-thieu-tinh-nam-2026-126210402")))
    );

    private static final Map<Topic, List<String>> GALLERY_ARTICLES = Map.of(
            Topic.SEASON, List.of("mot-buoi-theo-nhip-thu-hoach-vai", "chuan-bi-chuyen-tham-vuon-vai", "doc-lich-mua-vai-luc-ngan"),
            Topic.LANDSCAPE, List.of("tu-vuon-vai-den-ho-khuon-than", "ket-hop-hai-vai-voi-ho-cam-son-va-den-ha", "chuan-bi-cho-chuyen-di-trong-ngay"),
            Topic.SPECIALTY, List.of("ghe-lang-nghe-mi-chu-sau-buoi-tham-vuon", "chon-dac-san-lam-qua", "bi-quyet-chon-va-bao-quan-vai-thieu-tuoi-di-xa")
    );

    private static final Map<Topic, List<String>> GALLERY_DESTINATIONS = Map.of(
            Topic.SEASON, List.of("vuon-vai-luc-ngan", "sinh-thai-bau-tien"),
            Topic.LANDSCAPE, List.of("ho-khuon-than", "ho-cam-son", "den-ha-hong-giang"),
            Topic.SPECIALTY, List.of("lang-nghe-mi-chu", "doi-cam-buoi-tan-moc")
    );

    private final SiteContentService pages;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final EditorialService editorial;

    public EditorialReading(SiteContentService pages, DestinationCatalog destinations,
                            SpecialtyCatalog specialties, EditorialService editorial) {
        this.pages = pages;
        this.destinations = destinations;
        this.specialties = specialties;
        this.editorial = editorial;
    }

    public Reading forArticle(EditorialEntry article) {
        var topic = article.content().topic();
        var guide = GUIDES.get(article.slug());
        var published = pages.findPublished(List.of("SEASON", "SPECIALTIES", SeasonBlock.RECAP_WINDOW.key()));
        var links = new ArrayList<Link>();
        if (published.containsKey("SEASON")) {
            if (article.slug().equals("nhin-lai-quang-ba-mua-vai-2026") && published.containsKey(SeasonBlock.RECAP_WINDOW.key())) {
                links.add(new Link("Niên vụ 2026 trong cẩm nang mùa vải", "/mua-vai-chin#mua-vai-2026"));
            } else if (topic == Topic.SEASON) {
                links.add(new Link("Xem lịch mùa vải", "/mua-vai-chin#lich-mua-vai"));
            } else if (topic == Topic.NEWS) {
                links.add(new Link("Khám phá mùa vải chín", "/mua-vai-chin"));
            }
        }

        var linkedPlaces = new ArrayList<Destination>();
        for (var slug : destinationSlugs(article)) {
            destinations.detail(slug).map(Destination.Detail::place).ifPresent(place -> {
                linkedPlaces.add(place);
                links.add(new Link(place.content().title(), "/dia-diem/" + place.slug()));
            });
        }

        var linkedProducts = new ArrayList<Specialty>();
        if (published.containsKey("SPECIALTIES")) {
            for (var slug : specialtySlugs(article)) {
                specialties.find(slug).ifPresent(product -> {
                    linkedProducts.add(product);
                    links.add(new Link(product.title(), "/dac-san/" + product.slug()));
                });
            }
        }

        Topic galleryTopic = resolveGalleryTopic(topic, guide, linkedPlaces, linkedProducts);
        Topic visible = visibleGallery(galleryTopic);
        List<EditorialEntry> galleryPhotos = visible == null
                ? List.of()
                : editorial.browse(Module.GALLERY, "", visible, 1).items().stream().limit(3).toList();
        Source resolvedSource = resolveSource(article, guide);
        return new Reading(
                links.isEmpty() ? List.of(new Link("Các địa điểm tham quan", "/dia-diem")) : List.copyOf(links),
                visible,
                resolvedSource,
                List.copyOf(linkedPlaces),
                List.copyOf(linkedProducts),
                galleryPhotos
        );
    }

    public List<EditorialEntry> articlesForGallery(Topic galleryTopic) {
        if (galleryTopic == null) {
            return List.of();
        }
        var slugs = GALLERY_ARTICLES.getOrDefault(galleryTopic, List.of());
        var resolved = slugs.stream()
                .flatMap(slug -> editorial.article(slug).stream())
                .toList();
        if (!resolved.isEmpty()) {
            return resolved;
        }
        return galleryTopic == Topic.SEASON
                ? editorial.browse(Module.ARTICLE, "", Topic.SEASON, 1).items().stream().limit(3).toList()
                : List.of();
    }

    public List<Destination> destinationsForGallery(Topic galleryTopic) {
        if (galleryTopic == null) {
            return List.of();
        }
        return GALLERY_DESTINATIONS.getOrDefault(galleryTopic, List.of()).stream()
                .flatMap(slug -> destinations.detail(slug).stream())
                .map(Destination.Detail::place)
                .toList();
    }

    public String galleryTopicKeyForArticleGroup(Topic articleTopic) {
        if (articleTopic == null) {
            return null;
        }
        Topic target = switch (articleTopic) {
            case SEASON -> Topic.SEASON;
            case GUIDE -> Topic.LANDSCAPE;
            case NEWS -> Topic.SEASON;
            default -> null;
        };
        Topic visible = visibleGallery(target);
        return visible == null ? null : visible.key();
    }

    static List<String> destinationSlugs(EditorialEntry article) {
        var fromEntry = article.content().linkedDestinationSlugs();
        if (!fromEntry.isEmpty()) {
            return fromEntry;
        }
        var guide = GUIDES.get(article.slug());
        return guide == null ? List.of() : guide.places();
    }

    static List<String> specialtySlugs(EditorialEntry article) {
        var fromEntry = article.content().linkedSpecialtySlugs();
        if (!fromEntry.isEmpty()) {
            return fromEntry;
        }
        var guide = GUIDES.get(article.slug());
        return guide == null ? List.of() : guide.products();
    }

    private static Topic resolveGalleryTopic(Topic articleTopic, Guide guide,
                                             List<Destination> places, List<Specialty> products) {
        if (guide != null && guide.gallery() != null) {
            return guide.gallery();
        }
        if (articleTopic == Topic.SEASON) {
            return Topic.SEASON;
        }
        if (!products.isEmpty()) {
            return Topic.SPECIALTY;
        }
        if (places.stream().anyMatch(place -> place.content().category() == DestinationCategory.LANDSCAPE)) {
            return Topic.LANDSCAPE;
        }
        return null;
    }

    private static Source resolveSource(EditorialEntry article, Guide guide) {
        String url = article.content().verifiedSourceUrl();
        if (url != null) {
            String title = article.content().sourceTitle();
            return new Source(title == null || title.isBlank() ? "Nguồn thông tin tham khảo" : title, url);
        }
        return guide == null ? null : guide.source();
    }

    private Topic visibleGallery(Topic topic) {
        if (topic == null || editorial.browse(Module.GALLERY, "", topic, 1).totalItems() == 0) {
            return null;
        }
        return topic;
    }

    public record Link(String title, String path) {}
    public record Source(String title, String url) {}
    public record Reading(List<Link> links, Topic gallery, Source source,
                          List<Destination> places, List<Specialty> products,
                          List<EditorialEntry> galleryPhotos) {
        public Reading(List<Link> links, Topic gallery, Source source) {
            this(links, gallery, source, List.of(), List.of(), List.of());
        }

        public Reading(List<Link> links, Topic gallery, Source source,
                       List<Destination> places, List<Specialty> products) {
            this(links, gallery, source, places, products, List.of());
        }
    }

    private record Guide(List<String> places, List<String> products, Topic gallery, Source source) {}
}
