package vn.edu.lucngan.dto;

import java.math.BigDecimal;
import java.net.URI;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.IntStream;

public record Specialty(
        String slug, String title, SpecialtyCategory category, String origin,
        String summary, String description, String imageFile, String sourceUrl,
        BigDecimal price, String priceUnit, String priceSourceUrl, String imageKey, boolean featured,
        Profile profile
) {
    public Specialty(
            String slug, String title, SpecialtyCategory category, String origin,
            String summary, String description, String imageFile, String sourceUrl,
            BigDecimal price, String priceUnit, String priceSourceUrl, String imageKey, boolean featured
    ) {
        this(slug, title, category, origin, summary, description, imageFile, sourceUrl,
                price, priceUnit, priceSourceUrl, imageKey, featured, Profile.empty());
    }

    public Profile effectiveProfile() {
        return profile == null ? Profile.empty() : profile;
    }

    public List<String> readingParagraphs() {
        var story = effectiveProfile().story();
        var text = story == null || story.isBlank() ? description : story;
        return TopicContentSupport.splitParagraphs(text == null ? null : text.replace("\r\n", "\n"));
    }

    public String imagePath() {
        if (hasUploadedImage()) {
            return "/dac-san/anh/" + slug;
        }
        return fallbackImagePath();
    }

    public boolean hasUploadedImage() {
        return imageKey != null && imageKey.matches("[0-9a-f-]{36}\\.(?:jpg|png)");
    }

    public String imageAlt() {
        return (hasUploadedImage() ? "Ảnh " : "Ảnh minh họa ") + title;
    }

    public String fallbackImagePath() {
        return imageFile != null && imageFile.matches("[a-z0-9-]{1,64}\\.webp")
                ? "/images/" + imageFile : null;
    }

    public String verifiedSource() {
        return httpsUrl(sourceUrl);
    }

    public String verifiedPriceSource() {
        return httpsUrl(priceSourceUrl);
    }

    public String priceLabel() {
        if (!hasReferencePrice()) {
            return "Giá tham khảo đang cập nhật";
        }

        var currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN"));
        return currency.format(price) + " / " + priceUnit;
    }

    public boolean hasReferencePrice() {
        return price != null && price.signum() > 0 && priceUnit != null
                && !priceUnit.isBlank() && verifiedPriceSource() != null;
    }

    public List<Integer> calendarMonths() {
        return IntStream.rangeClosed(1, 12).boxed().toList();
    }

    public static String httpsUrl(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            var uri = URI.create(raw);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null && uri.getUserInfo() == null ? raw : null;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    public record Profile(
            String certification,
            String seasonWindow,
            String harvestMonths,
            String story,
            String characteristics,
            String processSteps,
            String culinaryUses,
            String storageGuide,
            String relatedDestinationSlug
    ) {
        private static final Profile EMPTY = new Profile(null, null, null, null, null, null, null, null, null);

        public static Profile empty() {
            return EMPTY;
        }

        public boolean hasText(String value) {
            return value != null && !value.isBlank();
        }

        public boolean hasHarvestCalendar() {
            return !activeMonths().isEmpty();
        }

        public Set<Integer> activeMonths() {
            if (harvestMonths == null || harvestMonths.isBlank()) {
                return Set.of();
            }
            var months = new LinkedHashSet<Integer>();
            for (String token : harvestMonths.split(",")) {
                var trimmed = token.strip();
                if (trimmed.matches("1[0-2]|[1-9]")) {
                    months.add(Integer.parseInt(trimmed));
                }
            }
            return Set.copyOf(months);
        }

        public boolean isMonthActive(int month) {
            return activeMonths().contains(month);
        }

        public List<String> certificationBadges() {
            if (certification == null || certification.isBlank()) {
                return List.of();
            }
            return Arrays.stream(certification.split("[·;]"))
                    .map(String::strip)
                    .filter(badge -> !badge.isEmpty())
                    .toList();
        }

        public List<ProcessStep> steps() {
            if (processSteps == null || processSteps.isBlank()) {
                return List.of();
            }
            return Arrays.stream(processSteps.split("\\R+"))
                    .map(String::strip)
                    .filter(line -> !line.isEmpty())
                    .map(ProcessStep::parse)
                    .toList();
        }

        public String safeDestinationSlug() {
            if (relatedDestinationSlug == null || relatedDestinationSlug.isBlank()) {
                return null;
            }
            var trimmed = relatedDestinationSlug.strip();
            return trimmed.matches("[a-z0-9]+(?:-[a-z0-9]+)*") ? trimmed : null;
        }
    }

    public record ProcessStep(String title, String detail) {
        static ProcessStep parse(String line) {
            int separator = line.indexOf(':');
            if (separator > 0 && separator < line.length() - 1) {
                return new ProcessStep(line.substring(0, separator).strip(), line.substring(separator + 1).strip());
            }
            return new ProcessStep("", line);
        }

        public boolean hasTitle() {
            return title != null && !title.isEmpty();
        }
    }
}
