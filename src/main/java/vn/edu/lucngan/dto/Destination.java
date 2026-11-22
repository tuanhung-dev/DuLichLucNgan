package vn.edu.lucngan.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

public record Destination(int id, String slug, Content content, Photo cover) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Content(
            String title, DestinationCategory category, String area, String summary, String description,
            String sourceUrl, String mapUrl, int sortOrder, boolean featured, Profile profile
    ) {
        public Content(
                String title, DestinationCategory category, String area, String summary, String description,
                String sourceUrl, String mapUrl, int sortOrder, boolean featured
        ) {
            this(title, category, area, summary, description, sourceUrl, mapUrl, sortOrder, featured, Profile.empty());
        }

        public Profile effectiveProfile() {
            return profile == null ? Profile.empty() : profile;
        }

        public String verifiedSource() {
            return Specialty.httpsUrl(sourceUrl);
        }

        public String verifiedMap() {
            return DestinationForm.googleMapsUrl(mapUrl);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Profile(
            String bestSeason,
            String idealHours,
            String suggestedDuration,
            String distanceFromCenter,
            String landscapeStory,
            String highlights,
            String gettingThere,
            String visitorNotes,
            String specialtySlugs,
            Double latitude,
            Double longitude
    ) {
        private static final Profile EMPTY = new Profile(null, null, null, null, null, null, null, null, null, null, null);

        public Profile(
                String bestSeason, String idealHours, String suggestedDuration, String distanceFromCenter,
                String landscapeStory, String highlights, String gettingThere, String visitorNotes, String specialtySlugs
        ) {
            this(bestSeason, idealHours, suggestedDuration, distanceFromCenter, landscapeStory, highlights,
                    gettingThere, visitorNotes, specialtySlugs, null, null);
        }

        public static Profile empty() {
            return EMPTY;
        }

        public boolean hasText(String value) {
            return value != null && !value.isBlank();
        }

        public boolean hasQuickFacts() {
            return hasText(bestSeason) || hasText(idealHours)
                    || hasText(suggestedDuration) || hasText(distanceFromCenter);
        }

        public boolean hasCoordinates() {
            return latitude != null && longitude != null
                    && Double.isFinite(latitude) && Double.isFinite(longitude)
                    && latitude >= -90.0 && latitude <= 90.0
                    && longitude >= -180.0 && longitude <= 180.0;
        }

        public String coordinatesLabel() {
            return hasCoordinates()
                    ? String.format(Locale.ROOT, "%.4f° B, %.4f° Đ", latitude, longitude)
                    : null;
        }

        public String openStreetMapUrl() {
            return hasCoordinates()
                    ? String.format(Locale.ROOT, "https://www.openstreetmap.org/?mlat=%.5f&mlon=%.5f#map=14/%.5f/%.5f",
                    latitude, longitude, latitude, longitude)
                    : null;
        }

        public List<HighlightItem> highlightItems() {
            if (highlights == null || highlights.isBlank()) {
                return List.of();
            }
            return Arrays.stream(highlights.split("\\R+"))
                    .map(String::strip)
                    .filter(line -> !line.isEmpty())
                    .map(HighlightItem::parse)
                    .toList();
        }

        public List<String> linkedSpecialtySlugs() {
            if (specialtySlugs == null || specialtySlugs.isBlank()) {
                return List.of();
            }
            var result = new LinkedHashSet<String>();
            for (String token : specialtySlugs.split(",")) {
                var trimmed = token.strip();
                if (trimmed.matches("[a-z0-9]+(?:-[a-z0-9]+)*")) {
                    result.add(trimmed);
                }
            }
            return List.copyOf(result);
        }
    }

    public record HighlightItem(String title, String detail) {
        static HighlightItem parse(String line) {
            int separator = line.indexOf(':');
            if (separator > 0 && separator < line.length() - 1) {
                return new HighlightItem(line.substring(0, separator).strip(), line.substring(separator + 1).strip());
            }
            return new HighlightItem("", line);
        }

        public boolean hasTitle() {
            return title != null && !title.isEmpty();
        }
    }

    public record Photo(
            long id, String asset, boolean uploaded, String alt, String caption, boolean illustrative, int sortOrder
    ) {
        public String publicPath(String slug) {
            return uploaded ? "/dia-diem/" + slug + "/anh/" + id : staticPath();
        }

        public String adminPath(int destinationId) {
            return uploaded ? "/admin/dia-diem/" + destinationId + "/anh/" + id : staticPath();
        }

        private String staticPath() {
            return asset.matches("[a-z0-9-]{1,64}\\.webp") ? "/images/" + asset : null;
        }
    }

    public record Detail(Destination place, List<Photo> photos) {}

    public record Reference(int id, String slug, String title) {}
}
