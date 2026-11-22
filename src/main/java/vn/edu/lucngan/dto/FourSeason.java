package vn.edu.lucngan.dto;

import java.util.List;

public record FourSeason(
        String id,
        String name,
        String monthsLabel,
        String headline,
        String summary,
        List<String> highlights,
        List<LinkItem> places,
        List<LinkItem> specialties,
        String primaryPath,
        String primaryLabel,
        boolean current
) {
    public record LinkItem(String title, String path) {}
}
