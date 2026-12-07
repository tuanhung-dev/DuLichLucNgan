package vn.edu.lucngan.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.dto.TourLockState;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.SeasonVisitService;
import vn.edu.lucngan.service.SeoHelper;
import vn.edu.lucngan.service.SiteContentService;
import vn.edu.lucngan.service.SpecialtyCatalog;
import vn.edu.lucngan.service.TourAvailability;
import vn.edu.lucngan.service.TourCatalog;
import vn.edu.lucngan.service.TourLockService;

@Controller
public class TourController {
    private final TourCatalog catalog;
    private final SeasonVisitService seasons;
    private final TourAvailability availability;
    private final SiteContentService content;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final ObjectProvider<TourLockService> locksProvider;
    private final ObjectProvider<SeoHelper> seoProvider;
    private final ObjectProvider<ObjectMapper> jsonProvider;

    @Autowired
    public TourController(TourCatalog catalog, SeasonVisitService seasons, TourAvailability availability,
                          SiteContentService content, DestinationCatalog destinations,
                          SpecialtyCatalog specialties, EditorialService editorial,
                          ObjectProvider<TourLockService> locksProvider,
                          ObjectProvider<SeoHelper> seoProvider,
                          ObjectProvider<ObjectMapper> jsonProvider) {
        this.catalog = catalog;
        this.seasons = seasons;
        this.availability = availability;
        this.content = content;
        this.destinations = destinations;
        this.specialties = specialties;
        this.locksProvider = locksProvider;
        this.seoProvider = seoProvider;
        this.jsonProvider = jsonProvider;
    }

    @GetMapping({"/bai-viet", "/tour"})
    public String list(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "mua", defaultValue = "") String season,
                       @RequestParam(name = "diem", defaultValue = "") String destination,
                       @RequestParam(name = "tuTour", defaultValue = "") String fromTour,
                       @RequestParam(name = "trang", defaultValue = "1") int page, Model model) {
        var query = q.strip();
        if (query.length() > 100 || (!destination.isEmpty() && !destination.matches("[a-z0-9-]{1,100}"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var group = season.equals("vai") || season.equals("quanh-nam") ? season : "";
        var results = catalog.browse(query, group, destination, page, 12);
        var allPublished = catalog.publishedTours();
        var selectedDestination = destination.isEmpty()
                ? null
                : destinations.detail(destination).map(vn.edu.lucngan.dto.Destination.Detail::place).orElse(null);
        Optional<SeasonSchedule> schedule = allPublished.stream().anyMatch(tour -> tour.content().lycheeOnly())
                ? seasons.publishedSchedule() : Optional.empty();
        var statuses = allPublished.stream().collect(Collectors.toUnmodifiableMap(
                Tour::id, tour -> availability.statusWithLock(tour, schedule), (a, b) -> a));
        var locksService = locksProvider == null ? null : locksProvider.getIfAvailable();

        Map<Integer, List<Tour.StopView>> stopsByTourId = new LinkedHashMap<>();
        for (Tour tour : results.items()) {
            var detailOpt = catalog.detail(tour.slug());
            stopsByTourId.put(tour.id(), detailOpt.map(Tour.Detail::stops).orElse(List.of()));
        }

        String cleanFromTour = (fromTour != null && fromTour.matches("[a-z0-9-]{1,100}")) ? fromTour : "";

        model.addAttribute("results", results);
        model.addAttribute("allTours", allPublished);
        model.addAttribute("stopsByTourId", stopsByTourId);
        model.addAttribute("query", query);
        model.addAttribute("seasonFilter", group);
        model.addAttribute("destinationFilter", destination);
        model.addAttribute("fromTour", cleanFromTour);
        model.addAttribute("selectedDestination", selectedDestination);
        model.addAttribute("statuses", statuses);
        model.addAttribute("schedule", schedule.orElse(null));
        model.addAttribute("globalLock", locksService != null ? locksService.globalLock() : TourLockState.GlobalLock.unlocked());
        model.addAttribute("tourLocks", locksService != null ? locksService.activeTourLocksByTourId() : java.util.Map.of());
        return "tours/index";
    }

    @GetMapping({"/bai-viet/chuyen-de", "/bai-viet/chuyen-de/{slug}"})
    public String redirectLegacyGuideTopics() {
        return "redirect:/bai-viet";
    }

    @GetMapping({"/bai-viet/{slug}", "/tour/{slug}"})
    public String detail(@PathVariable("slug") String slug,
                         @RequestParam(name = "ngay", defaultValue = "") String date,
                         @RequestParam(name = "soNguoi", defaultValue = "") String group,
                         HttpServletRequest request, Model model) {
        var detail = catalog.detail(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var tour = detail.tour();
        var schedule = tour.content().lycheeOnly() ? seasons.publishedSchedule() : Optional.<SeasonSchedule>empty();
        var days = new TreeMap<Integer, List<Tour.StopView>>();
        for (var stop : detail.stops()) {
            days.computeIfAbsent(stop.stop().day(), ignored -> new ArrayList<>()).add(stop);
        }
        var stopSlugs = detail.stops().stream()
                .map(Tour.StopView::destinationSlug)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        var specialtyMap = new LinkedHashMap<String, Specialty>();
        if (content.findPublished("SPECIALTIES").isPresent()) {
            for (var stopSlug : stopSlugs) {
                destinations.detail(stopSlug).ifPresent(place ->
                        place.place().content().effectiveProfile().linkedSpecialtySlugs().stream()
                                .flatMap(itemSlug -> specialties.find(itemSlug).stream())
                                .forEach(item -> specialtyMap.putIfAbsent(item.slug(), item)));
                specialties.productsForDestination(stopSlug)
                        .forEach(item -> specialtyMap.putIfAbsent(item.slug(), item));
            }
        }
        var linkedSpecialties = specialtyMap.values().stream().limit(4).toList();

        var otherTours = catalog.publishedTours().stream()
                .filter(t -> !t.slug().equals(tour.slug()))
                .limit(3)
                .toList();

        var locksService = locksProvider == null ? null : locksProvider.getIfAvailable();
        var tourLockDecision = locksService != null
                ? locksService.checkTourDisplayLock(tour.id())
                : TourLockState.LockDecision.open();

        model.addAttribute("tour", tour);
        model.addAttribute("photos", detail.photos());
        model.addAttribute("days", days.entrySet().stream()
                .map(day -> new Tour.ItineraryDay(day.getKey(), day.getValue())).toList());
        model.addAttribute("schedule", schedule.orElse(null));
        model.addAttribute("status", availability.statusWithLock(tour, schedule));
        model.addAttribute("globalLock", locksService != null ? locksService.globalLock() : TourLockState.GlobalLock.unlocked());
        model.addAttribute("tourLockDecision", tourLockDecision);
        model.addAttribute("today", seasons.today());
        model.addAttribute("plannedDate", date.length() <= 10 ? date : "");
        model.addAttribute("groupSize", group.length() <= 10 ? group : "");
        model.addAttribute("check", date.isEmpty() && group.isEmpty() ? null : check(tour, date, group));
        model.addAttribute("showSeason", tour.content().lycheeOnly() && content.findPublished("SEASON").isPresent());
        model.addAttribute("linkedSpecialties", linkedSpecialties);
        model.addAttribute("otherTours", otherTours);

        var routeStops = buildRouteStops(detail.stops());
        model.addAttribute("hasTourRouteMap", !routeStops.isEmpty());
        model.addAttribute("tourRouteStops", routeStops);
        model.addAttribute("tourRouteStopsJson", toRouteJson(routeStops));

        String coverPath = tour.cover() != null ? tour.cover().publicPath(tour.slug()) : null;
        if (coverPath != null) {
            model.addAttribute("seoImage", coverPath);
        }
        model.addAttribute("seoType", "article");
        var seo = seoProvider == null ? null : seoProvider.getIfAvailable();
        if (seo != null) {
            model.addAttribute("structuredDataJson",
                    seo.tourJsonLd(SeoHelper.baseUrl(request), tour, coverPath));
        }
        return "tours/detail";
    }

    private List<RouteStop> buildRouteStops(List<Tour.StopView> stops) {
        List<RouteStop> out = new ArrayList<>();
        int index = 0;
        for (var stop : stops) {
            if (stop.destinationSlug() == null) {
                continue;
            }
            var placeOpt = destinations.detail(stop.destinationSlug());
            if (placeOpt.isEmpty()) {
                continue;
            }
            var place = placeOpt.get().place();
            var profile = place.content().effectiveProfile();
            if (!profile.hasCoordinates()) {
                continue;
            }
            index++;
            out.add(new RouteStop(
                    index,
                    stop.stop().day(),
                    stop.stop().title(),
                    place.slug(),
                    place.content().title(),
                    place.content().area(),
                    place.content().category().code(),
                    place.content().category().label(),
                    profile.latitude(),
                    profile.longitude(),
                    stop.stop().note()
            ));
        }
        return out;
    }

    private String toRouteJson(List<RouteStop> stops) {
        var mapper = jsonProvider == null ? null : jsonProvider.getIfAvailable();
        if (mapper == null || stops.isEmpty()) {
            return "[]";
        }
        try {
            return mapper.writeValueAsString(stops).replace("</", "<\\/");
        } catch (JsonProcessingException exception) {
            return "[]";
        }
    }

    public record RouteStop(
            int stepNumber,
            int day,
            String stopTitle,
            String destinationSlug,
            String destinationTitle,
            String area,
            String categoryCode,
            String categoryLabel,
            double lat,
            double lng,
            String note
    ) {}

    private TourAvailability.Check check(Tour tour, String date, String group) {
        if (!date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") || !group.matches("[0-9]{1,10}")) {
            return new TourAvailability.Check(false, "Chọn ngày và nhập số khách hợp lệ.");
        }
        try {
            return availability.check(tour, LocalDate.parse(date), Integer.parseInt(group));
        } catch (DateTimeParseException | NumberFormatException exception) {
            return new TourAvailability.Check(false, "Kiểm tra lại ngày và số khách đã nhập.");
        }
    }
}
