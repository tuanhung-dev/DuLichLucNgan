package vn.edu.lucngan.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lucngan.dto.EditorialEntry;
import vn.edu.lucngan.dto.SeasonSchedule;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.dto.Tour;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.SeasonVisitService;
import vn.edu.lucngan.service.SiteContentService;
import vn.edu.lucngan.service.SpecialtyCatalog;
import vn.edu.lucngan.service.TourAvailability;
import vn.edu.lucngan.service.TourCatalog;

@Controller
public class TourController {
    private final TourCatalog catalog;
    private final SeasonVisitService seasons;
    private final TourAvailability availability;
    private final SiteContentService content;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final EditorialService editorial;

    public TourController(TourCatalog catalog, SeasonVisitService seasons, TourAvailability availability,
                          SiteContentService content, DestinationCatalog destinations,
                          SpecialtyCatalog specialties, EditorialService editorial) {
        this.catalog = catalog;
        this.seasons = seasons;
        this.availability = availability;
        this.content = content;
        this.destinations = destinations;
        this.specialties = specialties;
        this.editorial = editorial;
    }

    @GetMapping("/tour")
    public String list(@RequestParam(name = "q", defaultValue = "") String q,
                       @RequestParam(name = "mua", defaultValue = "") String season,
                       @RequestParam(name = "diem", defaultValue = "") String destination,
                       @RequestParam(name = "trang", defaultValue = "1") int page, Model model) {
        var query = q.strip();
        if (query.length() > 100 || (!destination.isEmpty() && !destination.matches("[a-z0-9-]{1,100}"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var group = season.equals("vai") || season.equals("quanh-nam") ? season : "";
        var results = catalog.browse(query, group, destination, page, 6);
        Optional<SeasonSchedule> schedule = results.items().stream().anyMatch(tour -> tour.content().lycheeOnly())
                ? seasons.publishedSchedule() : Optional.empty();
        var statuses = results.items().stream().collect(Collectors.toUnmodifiableMap(
                Tour::id, tour -> TourAvailability.status(tour, schedule)));
        model.addAttribute("results", results);
        model.addAttribute("query", query);
        model.addAttribute("seasonFilter", group);
        model.addAttribute("destinationFilter", destination);
        model.addAttribute("statuses", statuses);
        return "tours/index";
    }

    @GetMapping("/tour/{slug}")
    public String detail(@PathVariable("slug") String slug,
                         @RequestParam(name = "ngay", defaultValue = "") String date,
                         @RequestParam(name = "soNguoi", defaultValue = "") String group, Model model) {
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

        var articleMap = new LinkedHashMap<Long, EditorialEntry>();
        for (var stopSlug : stopSlugs) {
            editorial.articlesForDestination(stopSlug)
                    .forEach(entry -> articleMap.putIfAbsent(entry.id(), entry));
        }
        var relatedArticles = articleMap.values().stream().limit(3).toList();

        model.addAttribute("tour", tour);
        model.addAttribute("photos", detail.photos());
        model.addAttribute("days", days.entrySet().stream()
                .map(day -> new Tour.ItineraryDay(day.getKey(), day.getValue())).toList());
        model.addAttribute("schedule", schedule.orElse(null));
        model.addAttribute("status", TourAvailability.status(tour, schedule));
        model.addAttribute("today", seasons.today());
        model.addAttribute("plannedDate", date.length() <= 10 ? date : "");
        model.addAttribute("groupSize", group.length() <= 10 ? group : "");
        model.addAttribute("check", date.isEmpty() && group.isEmpty() ? null : check(tour, date, group));
        model.addAttribute("showSeason", tour.content().lycheeOnly() && content.findPublished("SEASON").isPresent());
        model.addAttribute("linkedSpecialties", linkedSpecialties);
        model.addAttribute("relatedArticles", relatedArticles);
        return "tours/detail";
    }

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
