package vn.edu.lucngan.dto;

import java.util.List;

public record SpecialtyPage<T>(List<T> items, int totalItems, int number, int totalPages) {
    public static <T> SpecialtyPage<T> from(List<T> matches, int requestedPage, int pageSize) {
        int totalPages = Math.max(1, (int) Math.ceil((double) matches.size() / pageSize));
        int page = Math.max(1, Math.min(requestedPage, totalPages));
        int first = (page - 1) * pageSize;
        return new SpecialtyPage<>(matches.subList(first, first + Math.min(pageSize, matches.size() - first)),
                matches.size(), page, totalPages);
    }
}
