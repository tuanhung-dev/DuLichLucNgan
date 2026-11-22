package vn.edu.lucngan.dto;

import java.util.List;

public record DestinationPage<T>(List<T> items, int totalItems, int number, int totalPages) {
    public static int pages(int total, int size) {
        return Math.max(1, (int) (((long) total + size - 1) / size));
    }

    public static int number(int requested, int totalPages) {
        return Math.max(1, Math.min(requested, totalPages));
    }

    public static <T> DestinationPage<T> from(List<T> matches, int requested, int size) {
        int pages = pages(matches.size(), size);
        int page = number(requested, pages);
        int start = (page - 1) * size;
        return new DestinationPage<>(matches.subList(start, start + Math.min(size, matches.size() - start)),
                matches.size(), page, pages);
    }
}
