package vn.edu.lucngan.dto;

import java.net.URI;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record SeasonSchedule(LocalDate startsOn, LocalDate endsOn, String sourceUrl) {
    private static final DateTimeFormatter VIETNAMESE_DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.forLanguageTag("vi-VN"));

    public String displayDates() {
        return startsOn.format(VIETNAMESE_DATE) + " – " + endsOn.format(VIETNAMESE_DATE);
    }

    public static boolean isHttpsSource(String source) {
        if (source == null || source.isBlank()) {
            return false;
        }
        try {
            var uri = URI.create(source);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null && uri.getRawUserInfo() == null;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
