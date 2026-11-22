package vn.edu.lucngan.dto;

import java.util.List;

/**
 * Verified satellite stop, cooperative (HTX), production workshop, or raw-material zone
 * connecting a Destination and/or Specialty to real-world locations in Luc Ngan.
 */
public record FieldHub(
        String slug,
        String name,
        String roleBadge,
        String location,
        String highlight,
        String visitorGuide,
        List<String> destinationSlugs,
        List<String> specialtySlugs,
        String sourceLabel,
        String sourceUrl
) {
    public String verifiedSourceUrl() {
        return Specialty.httpsUrl(sourceUrl);
    }

    public String primaryDestinationSlug() {
        return destinationSlugs == null || destinationSlugs.isEmpty() ? null : destinationSlugs.get(0);
    }

    public String primarySpecialtySlug() {
        return specialtySlugs == null || specialtySlugs.isEmpty() ? null : specialtySlugs.get(0);
    }
}
