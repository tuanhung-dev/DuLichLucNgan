package vn.edu.lucngan.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public record Tour(int id, String slug, Content content, Photo cover, boolean itineraryUnavailable) {
    public record Content(
            String title, String summary, String description, int durationMinutes,
            int minGroup, Integer maxGroup, boolean lycheeOnly,
            BigDecimal price, String priceUnit, String priceSourceUrl
    ) {
        public static final int PRIVATE_SURCHARGE_PERCENT = 30;
        public static final int AUTO_APPROVE_MIN_GROUP = 5;
        public static final int STANDARD_DEPARTURE_MIN = 5;
        public static final int STANDARD_DEPARTURE_MAX = 10;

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
            if (price == null || price.signum() <= 0 || priceUnit == null || priceUnit.isBlank()) {
                return null;
            }
            return formatVnd(price) + " / " + priceUnit;
        }

        public String privateUnderFivePriceLabel() {
            BigDecimal unit = appliedUnitPrice(1, true);
            if (unit == null || priceUnit == null || priceUnit.isBlank()) {
                return null;
            }
            return formatVnd(unit) + " / " + priceUnit;
        }

        public BigDecimal childPrice() {
            if (price == null || price.signum() <= 0) {
                return null;
            }
            return price.multiply(BigDecimal.valueOf(65))
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        }

        public String childPriceLabel() {
            BigDecimal cp = childPrice();
            if (cp == null || priceUnit == null || priceUnit.isBlank()) {
                return null;
            }
            return formatVnd(cp) + " / trẻ em";
        }

        public BigDecimal smallGroupPrice() {
            if (price == null || price.signum() <= 0) {
                return null;
            }
            return price.multiply(BigDecimal.valueOf(115))
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        }

        public String smallGroupPriceLabel() {
            BigDecimal sgp = smallGroupPrice();
            if (sgp == null || priceUnit == null || priceUnit.isBlank()) {
                return null;
            }
            return formatVnd(sgp) + " / " + priceUnit;
        }

        public BigDecimal privateGroupPrice() {
            return appliedUnitPrice(1, true);
        }

        public String privateGroupPriceLabel() {
            return privateUnderFivePriceLabel();
        }

        public BigDecimal seniorPrice() {
            if (price == null || price.signum() <= 0) {
                return null;
            }
            return price.multiply(BigDecimal.valueOf(90))
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        }

        public String seniorPriceLabel() {
            BigDecimal sp = seniorPrice();
            if (sp == null || priceUnit == null || priceUnit.isBlank()) {
                return null;
            }
            return formatVnd(sp) + " / " + priceUnit;
        }

        public static int surchargePercent(int groupSize, boolean privateTour) {
            return privateTour && groupSize < AUTO_APPROVE_MIN_GROUP ? PRIVATE_SURCHARGE_PERCENT : 0;
        }

        public BigDecimal appliedUnitPrice(int groupSize, boolean privateTour) {
            if (price == null || price.signum() <= 0) {
                return null;
            }
            int surcharge = surchargePercent(groupSize, privateTour);
            if (surcharge == 0) {
                return price;
            }
            return price.multiply(BigDecimal.valueOf(100L + surcharge))
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        }

        public BigDecimal estimateTotal(int groupSize, boolean privateTour) {
            BigDecimal unit = appliedUnitPrice(groupSize, privateTour);
            return unit == null ? null : unit.multiply(BigDecimal.valueOf(Math.max(1, groupSize)));
        }

        public static String formatVnd(BigDecimal amount) {
            if (amount == null) {
                return null;
            }
            return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN")).format(amount);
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
