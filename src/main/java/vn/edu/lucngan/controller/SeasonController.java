package vn.edu.lucngan.controller;

import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.Destination;
import vn.edu.lucngan.dto.DestinationCategory;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.dto.EditorialEntry.Topic;
import vn.edu.lucngan.dto.SeasonGuideSection;
import vn.edu.lucngan.dto.SeasonInquiryForm;
import vn.edu.lucngan.dto.SeasonPage;
import vn.edu.lucngan.dto.SeasonTopicPage;
import vn.edu.lucngan.dto.Specialty;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.SeasonContentService;
import vn.edu.lucngan.service.SeasonTopicCatalog;
import vn.edu.lucngan.service.SeasonVisitService;
import vn.edu.lucngan.service.SeoHelper;
import vn.edu.lucngan.service.SpecialtyCatalog;
import vn.edu.lucngan.service.TopicCrossLinkService;
import vn.edu.lucngan.service.TourCatalog;

@Controller
public class SeasonController {
    private static final Logger LOGGER = LoggerFactory.getLogger(SeasonController.class);
    private final SeasonContentService siteContent;
    private final SeasonVisitService visits;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;
    private final EditorialService editorial;
    private final TourCatalog tours;
    private final SeasonTopicCatalog seasonTopics;
    private final TopicCrossLinkService crossLinks;
    private final SeoHelper seo;

    public SeasonController(SeasonContentService siteContent, SeasonVisitService visits,
                            DestinationCatalog destinations, SpecialtyCatalog specialties,
                            EditorialService editorial, TourCatalog tours,
                            SeasonTopicCatalog seasonTopics, TopicCrossLinkService crossLinks,
                            SeoHelper seo) {
        this.siteContent = siteContent;
        this.visits = visits;
        this.destinations = destinations;
        this.specialties = specialties;
        this.editorial = editorial;
        this.tours = tours;
        this.seasonTopics = seasonTopics;
        this.crossLinks = crossLinks;
        this.seo = seo;
    }

    @GetMapping("/mua-vai-chin")
    public String index(Model model) {
        model.addAttribute("inquiry", new SeasonInquiryForm("", "", "", ""));
        return render(publishedPage(), model, visits.acceptsInquiries());
    }

    @GetMapping("/mua-vai-chin/{slug}")
    public String topic(@PathVariable("slug") String slug, Model model) {
        var seasonPage = publishedPage();
        var topicPage = seasonTopics.findPublished(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var guideChapter = topicPage.guideTopic()
                .flatMap(target -> seasonPage.guide().stream()
                        .filter(section -> section.topic() == target)
                        .findFirst())
                .orElse(null);
        var sources = topicPage.guideTopic()
                .map(SeasonGuideSection.Topic::sources)
                .orElse(List.of());
        var allTopics = seasonTopics.publishedPages();
        var pager = crossLinks.pager(allTopics, topicPage.slug(), SeasonTopicPage::slug);
        var schedule = visits.publishedSchedule().orElse(null);

        model.addAttribute("topicPage", topicPage);
        model.addAttribute("guideChapter", guideChapter);
        model.addAttribute("sources", sources);
        model.addAttribute("linkedDestinations", crossLinks.resolveDestinations(topicPage.destinationSlugs()));
        model.addAttribute("linkedSpecialties",
                crossLinks.resolveSpecialties(topicPage.specialtySlugs(), seasonPage.specialtiesPublished()));
        model.addAttribute("linkedArticles", crossLinks.resolveArticles(topicPage.articleSlugs()));
        model.addAttribute("allTopics", allTopics);
        model.addAttribute("prevTopic", pager.previous());
        model.addAttribute("nextTopic", pager.next());
        model.addAttribute("schedule", schedule);
        model.addAttribute("scheduleLabel", schedule == null ? "" : visits.scheduleLabel(schedule));
        return "season/topic";
    }

    @PostMapping("/mua-vai-chin/tu-van")
    public String inquire(@Valid @ModelAttribute("inquiry") SeasonInquiryForm form,
                          BindingResult errors, Model model, RedirectAttributes redirect) {
        var page = publishedPage();
        if (!visits.acceptsInquiries()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        if (errors.hasErrors()) {
            return render(page, model, true);
        }

        try {
            visits.submitInquiry(form);
        } catch (DataAccessException exception) {
            LOGGER.warn("Could not save a season inquiry: {}", exception.getClass().getSimpleName());
            errors.reject("inquiry.store", "Chưa gửi được câu hỏi. Vui lòng thử lại.");
            return render(page, model, true);
        }

        redirect.addFlashAttribute("inquirySent", true);
        return "redirect:/mua-vai-chin#hoi-tu-van";
    }

    private SeasonPage publishedPage() {
        return siteContent.publishedPage()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String render(SeasonPage page, Model model, boolean canInquire) {
        var schedule = visits.publishedSchedule().orElse(null);
        var orchards = destinations.browse("", Optional.of(DestinationCategory.ORCHARD), 1, 3).items();
        var complementaryPlaces = Stream.of("ho-khuon-than", "ho-cam-son", "den-ha-hong-giang", "lang-nghe-mi-chu")
                .flatMap(slug -> destinations.detail(slug).stream())
                .map(Destination.Detail::place)
                .limit(3)
                .toList();
        List<Specialty> seasonSpecialties = page.specialtiesPublished()
                ? Stream.of("mat-ong", "vai-chin-som", "vai-thieu", "vai-thieu-say-kho")
                        .flatMap(slug -> specialties.find(slug).stream())
                        .toList()
                : List.of();
        var seasonArticles = editorial.browse(Module.ARTICLE, "", Topic.SEASON, 1).items().stream()
                .limit(3)
                .toList();
        var seasonalTours = tours.browse("", "vai", "", 1, 2).items();
        var topicPages = seasonTopics.publishedPages();
        Map<String, String> topicLinksByKey = new LinkedHashMap<>();
        for (SeasonTopicPage topicPage : topicPages) {
            topicLinksByKey.put(topicPage.topicKey(), topicPage.detailPath());
        }

        model.addAttribute("page", page.intro());
        model.addAttribute("season", page);
        model.addAttribute("schedule", schedule);
        model.addAttribute("scheduleLabel", schedule == null ? "" : visits.scheduleLabel(schedule));
        model.addAttribute("inquiryEnabled", canInquire);
        model.addAttribute("orchards", orchards);
        model.addAttribute("complementaryPlaces", complementaryPlaces);
        model.addAttribute("seasonSpecialties", seasonSpecialties);
        model.addAttribute("seasonArticles", seasonArticles);
        model.addAttribute("seasonalTours", seasonalTours);
        model.addAttribute("topicPages", topicPages);
        model.addAttribute("topicLinksByKey", topicLinksByKey);
        if (page.cover() != null) {
            model.addAttribute("seoImage", page.cover().publicUrl());
        }
        String baseUrl = java.util.Objects.toString(model.getAttribute("siteBaseUrl"), "");
        model.addAttribute("structuredDataJson", seo.seasonJsonLd(baseUrl, page, schedule));
        return "season/index";
    }
}
