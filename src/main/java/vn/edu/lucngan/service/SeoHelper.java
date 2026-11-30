package vn.edu.lucngan.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.SeasonPage;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.dto.Tour;

@Service
public class SeoHelper {
    private final ObjectMapper json;

    public SeoHelper(ObjectMapper json) {
        this.json = json;
    }

    public static String baseUrl(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String scheme = request.getScheme();
        String host = request.getServerName();
        int port = request.getServerPort();
        String context = request.getContextPath() == null ? "" : request.getContextPath();
        boolean defaultPort = ("http".equalsIgnoreCase(scheme) && port == 80)
                || ("https".equalsIgnoreCase(scheme) && port == 443);
        return scheme + "://" + host + (defaultPort ? "" : ":" + port) + context;
    }

    public static String absoluteUrl(String baseUrl, String path) {
        if (path == null || path.isBlank()) {
            return baseUrl == null ? "" : baseUrl;
        }
        if (path.startsWith("http://") || path.startsWith("https://")) {
            return path;
        }
        String cleanBase = baseUrl == null ? "" : baseUrl.replaceAll("/+$", "");
        String cleanPath = path.startsWith("/") ? path : "/" + path;
        return cleanBase + cleanPath;
    }

    public String homeJsonLd(String baseUrl, String title, String description) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("@context", "https://schema.org");
        data.put("@type", "TouristDestination");
        data.put("name", title == null || title.isBlank() ? "Du lịch Lục Ngạn" : title);
        data.put("description", description);
        data.put("url", absoluteUrl(baseUrl, "/"));
        data.put("image", absoluteUrl(baseUrl, "/images/vuon-vai.webp"));
        data.put("touristType", new String[]{"Du lịch sinh thái miệt vườn", "Du lịch văn hóa làng nghề", "Ẩm thực & Đặc sản địa phương"});
        Map<String, Object> geo = new LinkedHashMap<>();
        geo.put("@type", "GeoCoordinates");
        geo.put("latitude", 21.3742);
        geo.put("longitude", 106.5630);
        data.put("geo", geo);
        return serialize(data);
    }

    public String tourJsonLd(String baseUrl, Tour tour, String imagePath) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("@context", "https://schema.org");
        data.put("@type", "TouristTrip");
        data.put("name", tour.content().title());
        data.put("description", tour.content().summary());
        data.put("url", absoluteUrl(baseUrl, "/tour/" + tour.slug()));
        if (imagePath != null && !imagePath.isBlank()) {
            data.put("image", absoluteUrl(baseUrl, imagePath));
        }
        if (tour.content().price() != null && tour.content().price().signum() > 0) {
            Map<String, Object> offer = new LinkedHashMap<>();
            offer.put("@type", "Offer");
            offer.put("priceCurrency", "VND");
            offer.put("price", tour.content().price().toPlainString());
            offer.put("availability", "https://schema.org/InStock");
            data.put("offers", offer);
        }
        return serialize(data);
    }

    public String destinationJsonLd(String baseUrl, Destination destination, String imagePath) {
        var info = destination.content();
        var profile = info.effectiveProfile();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("@context", "https://schema.org");
        data.put("@type", "TouristDestination");
        data.put("name", info.title());
        data.put("description", info.summary());
        data.put("url", absoluteUrl(baseUrl, "/dia-diem/" + destination.slug()));
        if (imagePath != null && !imagePath.isBlank()) {
            data.put("image", absoluteUrl(baseUrl, imagePath));
        }
        if (profile.hasCoordinates()) {
            Map<String, Object> geo = new LinkedHashMap<>();
            geo.put("@type", "GeoCoordinates");
            geo.put("latitude", profile.latitude());
            geo.put("longitude", profile.longitude());
            data.put("geo", geo);
        }
        return serialize(data);
    }

    public String specialtyJsonLd(String baseUrl, Specialty item, String imagePath) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("@context", "https://schema.org");
        data.put("@type", "Product");
        data.put("name", item.title());
        data.put("description", item.summary());
        data.put("category", item.category().label());
        data.put("url", absoluteUrl(baseUrl, "/dac-san/" + item.slug()));
        if (imagePath != null && !imagePath.isBlank()) {
            data.put("image", absoluteUrl(baseUrl, imagePath));
        }
        Map<String, Object> brand = new LinkedHashMap<>();
        brand.put("@type", "Brand");
        brand.put("name", "Đặc sản Lục Ngạn");
        data.put("brand", brand);
        return serialize(data);
    }

    public String articleJsonLd(String baseUrl, EditorialEntry article) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("@context", "https://schema.org");
        data.put("@type", "Article");
        data.put("headline", article.content().title());
        data.put("description", article.content().summary());
        data.put("articleSection", article.content().topic().label());
        data.put("url", absoluteUrl(baseUrl, article.detailPath()));
        String img = article.publicImage();
        if (img != null && !img.isBlank()) {
            data.put("image", absoluteUrl(baseUrl, img));
        }
        if (article.publishedAt() != null) {
            data.put("datePublished", article.publishedAt().toLocalDate().toString());
        }
        if (article.updatedAt() != null) {
            data.put("dateModified", article.updatedAt().toLocalDate().toString());
        }
        Map<String, Object> publisher = new LinkedHashMap<>();
        publisher.put("@type", "Organization");
        publisher.put("name", "Du lịch Lục Ngạn");
        data.put("publisher", publisher);
        return serialize(data);
    }

    public String seasonJsonLd(String baseUrl, SeasonPage seasonPage, SeasonSchedule schedule) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("@context", "https://schema.org");
        data.put("@type", "TouristDestination");
        data.put("name", seasonPage.intro().title());
        data.put("description", seasonPage.intro().description());
        data.put("url", absoluteUrl(baseUrl, "/mua-vai-chin"));
        String coverImg = seasonPage.cover() != null ? seasonPage.cover().publicUrl() : "/images/vuon-vai.webp";
        data.put("image", absoluteUrl(baseUrl, coverImg));
        if (schedule != null) {
            Map<String, Object> event = new LinkedHashMap<>();
            event.put("@type", "Event");
            event.put("name", "Mùa vải chín Lục Ngạn");
            event.put("startDate", schedule.startsOn().toString());
            event.put("endDate", schedule.endsOn().toString());
            event.put("eventAttendanceMode", "https://schema.org/OfflineEventAttendanceMode");
            Map<String, Object> place = new LinkedHashMap<>();
            place.put("@type", "Place");
            place.put("name", "Lục Ngạn, Bắc Ninh");
            event.put("location", place);
            data.put("event", event);
        }
        return serialize(data);
    }

    private String serialize(Map<String, Object> data) {
        try {
            return json.writeValueAsString(data).replace("</", "<\\/");
        } catch (JsonProcessingException exception) {
            return null;
        }
    }
}
