package vn.edu.lucngan.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import vn.edu.lucngan.entity.PublicationStatus;

public record EditorialEntry(
        long id, Module module, String slug, Content content, PublicationStatus status,
        Content draft, int revision, LocalDateTime updatedAt, LocalDateTime publishedAt
) {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");

    public Content editable() {
        return draft != null ? draft : content;
    }

    public String publicImage() {
        return content.imageKey() != null ? module.publicPath() + "/anh/" + id : content.assetPath();
    }

    public String adminImage() {
        return editable().imageKey() != null ? module.adminPath() + "/anh/" + id : editable().assetPath();
    }

    public String detailPath() {
        return module.publicPath() + "/" + slug;
    }

    public String publishedDate() {
        return publishedAt == null ? "" : localDate(publishedAt);
    }

    public String updatedDate() {
        return localDate(updatedAt);
    }

    private static String localDate(LocalDateTime timestamp) {
        return timestamp.atOffset(ZoneOffset.UTC).atZoneSameInstant(VIETNAM).format(DATE);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(
            String title, Topic topic, String summary, String body, String imageKey, String staticImage,
            String imageAlt, String imageCredit, boolean featured, int position,
            String linkedDestinations, String linkedSpecialties, String sourceTitle, String sourceUrl
    ) {
        public Content(
                String title, Topic topic, String summary, String body, String imageKey, String staticImage,
                String imageAlt, String imageCredit, boolean featured, int position
        ) {
            this(title, topic, summary, body, imageKey, staticImage, imageAlt, imageCredit, featured, position,
                    null, null, null, null);
        }

        public String assetPath() {
            return staticImage != null && staticImage.matches("[a-z0-9-]{1,64}\\.webp")
                    ? "/images/" + staticImage : null;
        }

        public List<String> linkedDestinationSlugs() {
            return parseSlugs(linkedDestinations);
        }

        public List<String> linkedSpecialtySlugs() {
            return parseSlugs(linkedSpecialties);
        }

        public String verifiedSourceUrl() {
            return Specialty.httpsUrl(sourceUrl);
        }

        private static List<String> parseSlugs(String raw) {
            if (raw == null || raw.isBlank()) {
                return List.of();
            }
            var slugs = new LinkedHashSet<String>();
            for (String token : raw.split(",")) {
                var trimmed = token.strip();
                if (trimmed.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                    slugs.add(trimmed);
                }
            }
            return List.copyOf(slugs);
        }
    }

    public enum Module {
        ARTICLE("bai-viet", "Bài viết", "dbo.Articles", List.of(Topic.SEASON, Topic.GUIDE, Topic.NEWS)),
        GALLERY("thu-vien", "Thư viện ảnh", "dbo.GalleryImages", List.of(Topic.SEASON, Topic.LANDSCAPE, Topic.SPECIALTY));

        private final String path;
        private final String label;
        private final String table;
        private final List<Topic> topics;

        Module(String path, String label, String table, List<Topic> topics) {
            this.path = path;
            this.label = label;
            this.table = table;
            this.topics = topics;
        }

        public String label() { return label; }
        public String table() { return table; }
        public List<Topic> topics() { return topics; }
        public String publicPath() { return "/" + path; }
        public String adminPath() { return "/admin/" + path; }

        public Topic topic(String key) {
            return topics.stream().filter(topic -> topic.key().equals(key)).findFirst().orElse(null);
        }

        public static Module fromPath(String path) {
            return Arrays.stream(values()).filter(module -> module.path.equals(path)).findFirst().orElseThrow();
        }
    }

    public enum Topic {
        SEASON("mua-vai", "Mùa vải chín"), GUIDE("cam-nang", "Cẩm nang du lịch"), NEWS("tin-tuc", "Tin tức"),
        LANDSCAPE("phong-canh", "Phong cảnh"), SPECIALTY("dac-san", "Đặc sản");

        private final String key;
        private final String label;

        Topic(String key, String label) {
            this.key = key;
            this.label = label;
        }

        public String key() { return key; }
        public String label() { return label; }
    }
}
