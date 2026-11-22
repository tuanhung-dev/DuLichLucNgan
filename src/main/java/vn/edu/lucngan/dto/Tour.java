package vn.edu.lucngan.dto;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public record Tour(int id, String slug, Content content, Photo cover, boolean itineraryUnavailable) {
    public record Content(
            String title, String summary, String description, int durationMinutes,
            int minGroup, Integer maxGroup, boolean lycheeOnly,
            BigDecimal price, String priceUnit, String priceSourceUrl
    ) {
        public String durationLabel() {
            int hours = durationMinutes / 60;
            int minutes = durationMinutes % 60;
            if (hours == 0) {
                return minutes + " phút";
            }
            return minutes == 0 ? hours + " giờ" : hours + " giờ " + minutes + " phút";
        }

        public String groupLabel() {
            return maxGroup == null ? "Từ " + minGroup + " khách"
                    : maxGroup == minGroup ? minGroup + " khách" : minGroup + "–" + maxGroup + " khách";
        }

        public String verifiedPriceSource() {
            return Specialty.httpsUrl(priceSourceUrl);
        }

        public String priceLabel() {
            if (price == null || price.signum() <= 0 || priceUnit == null || priceUnit.isBlank()
                    || verifiedPriceSource() == null) {
                return null;
            }
            return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN")).format(price) + " / " + priceUnit;
        }
    }

    public record Stop(int day, int order, Integer destinationId, String title, String note) {}

    public record StopView(Stop stop, String destinationSlug, String destinationTitle) {
        public boolean unavailable() {
            return stop.destinationId() != null && destinationSlug == null;
        }
    }

    public record ItineraryDay(int number, List<StopView> stops) {}

    public record Photo(long id, String asset, boolean uploaded, String alt, String caption,
                        boolean illustrative, int sortOrder) {
        public String publicPath(String slug) {
            return uploaded ? "/tour/" + slug + "/anh/" + id : staticPath();
        }

        public String adminPath(int tourId) {
            return uploaded ? "/admin/tour/" + tourId + "/anh/" + id : staticPath();
        }

        private String staticPath() {
            return asset.matches("[a-z0-9-]{1,64}\\.webp") ? "/images/" + asset : null;
        }
    }

    public record Draft(Content content, List<Stop> stops) {}

    public record Detail(Tour tour, List<StopView> stops, List<Photo> photos) {}
}
