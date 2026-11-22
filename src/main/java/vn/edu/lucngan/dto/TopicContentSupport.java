package vn.edu.lucngan.dto;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Shared parsing, slug normalization, and formatting utilities for topic information pages.
 */
public final class TopicContentSupport {
    private static final String SLUG_REGEX = "[a-z0-9]+(?:-[a-z0-9]+)*";
    private static final String WEBP_REGEX = "[a-z0-9-]{1,64}\\.webp";

    private TopicContentSupport() {}

    public static boolean isValidSlug(String slug) {
        return slug != null && slug.matches(SLUG_REGEX);
    }

    public static String coverPath(String coverImage, String fallbackPath) {
        return coverImage != null && coverImage.matches(WEBP_REGEX)
                ? "/images/" + coverImage
                : fallbackPath;
    }

    public static List<FactItem> parseItems(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split("\\R+"))
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .map(FactItem::parse)
                .toList();
    }

    public static List<String> splitParagraphs(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split("\\R\\h*\\R"))
                .map(String::strip)
                .filter(paragraph -> !paragraph.isEmpty())
                .toList();
    }

    public static List<String> parseSlugs(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        var slugs = new LinkedHashSet<String>();
        for (String token : raw.split("[,\\s]+")) {
            var trimmed = token.strip();
            if (isValidSlug(trimmed)) {
                slugs.add(trimmed);
            }
        }
        return List.copyOf(slugs);
    }

    public static String normalizeSlugs(String raw, String message, int maxLength) {
        String cleaned = clean(raw);
        if (cleaned == null) {
            return null;
        }
        var slugs = new LinkedHashSet<String>();
        for (String token : cleaned.split("[,\\s]+")) {
            if (token.isEmpty()) {
                continue;
            }
            if (token.length() > 100 || !isValidSlug(token)) {
                throw new IllegalArgumentException(message);
            }
            slugs.add(token);
        }
        if (slugs.isEmpty()) {
            return null;
        }
        String joined = slugs.stream().collect(Collectors.joining(","));
        if (joined.length() > maxLength) {
            throw new IllegalArgumentException("Danh sách đường dẫn liên kết tối đa " + maxLength + " ký tự.");
        }
        return joined;
    }

    public static String clean(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    public static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    public record FactItem(String label, String detail) {
        static FactItem parse(String line) {
            int separator = line.indexOf(':');
            if (separator > 0 && separator < line.length() - 1) {
                return new FactItem(line.substring(0, separator).strip(), line.substring(separator + 1).strip());
            }
            return new FactItem("", line);
        }

        public boolean hasLabel() {
            return label != null && !label.isEmpty();
        }
    }
}
