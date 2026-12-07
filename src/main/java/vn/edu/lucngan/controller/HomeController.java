package vn.edu.lucngan.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lucngan.dto.HomeTopicPage;
import vn.edu.lucngan.service.FourSeasonsCatalog;
import vn.edu.lucngan.service.HomePageService;
import vn.edu.lucngan.service.HomeTopicCatalog;
import vn.edu.lucngan.service.SeasonVisitService;
import vn.edu.lucngan.service.SeoHelper;
import vn.edu.lucngan.service.SiteContentService;
import vn.edu.lucngan.service.TopicCrossLinkService;
import vn.edu.lucngan.service.TourCatalog;

@Controller
public class HomeController {
    private final HomePageService homePageService;
    private final FourSeasonsCatalog fourSeasons;
    private final HomeTopicCatalog homeTopics;
    private final TopicCrossLinkService crossLinks;
    private final SiteContentService siteContent;
    private final SeasonVisitService visits;
    private final ObjectProvider<SeoHelper> seoProvider;
    private final ObjectProvider<TourCatalog> toursProvider;

    public HomeController(HomePageService homePageService, FourSeasonsCatalog fourSeasons,
                          HomeTopicCatalog homeTopics, TopicCrossLinkService crossLinks,
                          SiteContentService siteContent, SeasonVisitService visits) {
        this(homePageService, fourSeasons, homeTopics, crossLinks, siteContent, visits, null, null);
    }

    public HomeController(HomePageService homePageService, FourSeasonsCatalog fourSeasons,
                          HomeTopicCatalog homeTopics, TopicCrossLinkService crossLinks,
                          SiteContentService siteContent, SeasonVisitService visits,
                          ObjectProvider<SeoHelper> seoProvider) {
        this(homePageService, fourSeasons, homeTopics, crossLinks, siteContent, visits, seoProvider, null);
    }

    @Autowired
    public HomeController(HomePageService homePageService, FourSeasonsCatalog fourSeasons,
                          HomeTopicCatalog homeTopics, TopicCrossLinkService crossLinks,
                          SiteContentService siteContent, SeasonVisitService visits,
                          ObjectProvider<SeoHelper> seoProvider,
                          ObjectProvider<TourCatalog> toursProvider) {
        this.homePageService = homePageService;
        this.fourSeasons = fourSeasons;
        this.homeTopics = homeTopics;
        this.crossLinks = crossLinks;
        this.siteContent = siteContent;
        this.visits = visits;
        this.seoProvider = seoProvider;
        this.toursProvider = toursProvider;
    }

    @GetMapping("/")
    public String home(HttpServletRequest request, Model model) {
        var home = homePageService.findPublishedHomePage()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var topicPages = homeTopics.publishedPages();
        Map<String, String> topicLinksByKey = new LinkedHashMap<>();
        for (HomeTopicPage topicPage : topicPages) {
            topicLinksByKey.put(topicPage.topicKey(), topicPage.detailPath());
        }
        var seo = seoProvider == null ? null : seoProvider.getIfAvailable();
        if (seo != null) {
            model.addAttribute("seoImage", "/images/vuon-vai.webp");
            model.addAttribute("structuredDataJson",
                    seo.homeJsonLd(SeoHelper.baseUrl(request), home.hero().title(), home.hero().description()));
        }
        var tourCatalog = toursProvider == null ? null : toursProvider.getIfAvailable();
        model.addAttribute("home", home);
        model.addAttribute("featuredTours", tourCatalog != null ? tourCatalog.publishedTours() : List.of());
        model.addAttribute("fourSeasons", fourSeasons.seasons());
        model.addAttribute("topicPages", topicPages);
        model.addAttribute("topicLinksByKey", topicLinksByKey);
        return "index";
    }

    @GetMapping("/trang-chu")
    public String homeRedirect() {
        return "redirect:/";
    }

    @GetMapping("/trang-chu/chuyen-de")
    public String topicsOverview() {
        return "redirect:/#chuyen-de-trang-chu";
    }

    @GetMapping("/trang-chu/chuyen-de/{slug}")
    public String topic(@PathVariable("slug") String slug, Model model) {
        var topicPage = homeTopics.findPublished(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var linkedDestinations = crossLinks.resolveDestinations(topicPage.destinationSlugs());
        var linkedSpecialties = crossLinks.resolveSpecialties(
                topicPage.specialtySlugs(), siteContent.findPublished("SPECIALTIES").isPresent());
        var sources = topicPage.topicInfo()
                .map(HomeTopicPage.Topic::sources)
                .orElse(List.of());
        var allTopics = homeTopics.publishedPages();
        var pager = crossLinks.pager(allTopics, topicPage.slug(), HomeTopicPage::slug);
        var schedule = visits.publishedSchedule().orElse(null);

        model.addAttribute("topicPage", topicPage);
        model.addAttribute("sources", sources);
        model.addAttribute("linkedDestinations", linkedDestinations);
        model.addAttribute("linkedSpecialties", linkedSpecialties);
        model.addAttribute("linkedArticles", List.of());
        model.addAttribute("allTopics", allTopics);
        model.addAttribute("prevTopic", pager.previous());
        model.addAttribute("nextTopic", pager.next());
        model.addAttribute("schedule", schedule);
        model.addAttribute("scheduleLabel", schedule == null ? "" : visits.scheduleLabel(schedule));
        return "home/topic";
    }
}
