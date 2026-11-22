package vn.edu.lucngan.controller;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lucngan.dto.ArticleTopicPage;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.service.ArticleTopicCatalog;
import vn.edu.lucngan.service.EditorialReading;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.FourSeasonsCatalog;
import vn.edu.lucngan.service.LocalImageStorage.ImageFile;
import vn.edu.lucngan.service.SeasonVisitService;
import vn.edu.lucngan.service.SiteContentService;
import vn.edu.lucngan.service.TopicCrossLinkService;

@Controller
public class EditorialController {
    private final EditorialService editor;
    private final EditorialReading reading;
    private final FourSeasonsCatalog fourSeasons;
    private final ArticleTopicCatalog articleTopics;
    private final TopicCrossLinkService crossLinks;
    private final SiteContentService siteContent;
    private final SeasonVisitService visits;

    public EditorialController(EditorialService editor, EditorialReading reading, FourSeasonsCatalog fourSeasons,
                               ArticleTopicCatalog articleTopics, TopicCrossLinkService crossLinks,
                               SiteContentService siteContent, SeasonVisitService visits) {
        this.editor = editor;
        this.reading = reading;
        this.fourSeasons = fourSeasons;
        this.articleTopics = articleTopics;
        this.crossLinks = crossLinks;
        this.siteContent = siteContent;
        this.visits = visits;
    }

    @GetMapping("/{section:bai-viet|thu-vien}")
    public String browse(@PathVariable("section") String section,
                         @RequestParam(name = "q", defaultValue = "") String query,
                         @RequestParam(name = "chu-de", defaultValue = "") String topicKey,
                         @RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        var module = Module.fromPath(section);
        var topic = module.topic(topicKey);
        String search = query.length() <= 120 ? query.strip() : query.substring(0, 120).strip();
        model.addAttribute("editorial", module);
        model.addAttribute("isArticle", module == Module.ARTICLE);
        boolean overview = search.isEmpty() && topicKey.isEmpty() && page <= 1;
        model.addAttribute("overview", overview);
        if (overview) {
            model.addAttribute("groups", editor.topics(module));
            if (module == Module.ARTICLE) {
                var topicPages = articleTopics.publishedPages();
                Map<String, String> topicLinksByKey = new LinkedHashMap<>();
                for (ArticleTopicPage topicPage : topicPages) {
                    topicLinksByKey.put(topicPage.topicKey(), topicPage.detailPath());
                }
                model.addAttribute("fourSeasons", fourSeasons.seasons());
                model.addAttribute("topicPages", topicPages);
                model.addAttribute("topicLinksByKey", topicLinksByKey);
            }
        } else {
            model.addAttribute("result", editor.browse(module, search, topic, page));
        }
        if (module == Module.GALLERY && search.isEmpty() && page == 1
                && ("dac-san".equals(topicKey) || "mua-vai".equals(topicKey))) {
            String slug = "dac-san".equals(topicKey) ? "mi-chu" : "vai-thieu";
            var associated = crossLinks.resolveSpecialties(
                    List.of(slug), siteContent.findPublished("SPECIALTIES").isPresent());
            associated.stream().findFirst().ifPresent(item -> model.addAttribute("galleryReading", item));
        }
        model.addAttribute("query", search);
        model.addAttribute("topicKey", topic == null ? "" : topic.key());
        return "editorial/index";
    }

    @GetMapping("/bai-viet/chuyen-de")
    public String guideTopicsOverview() {
        return "redirect:/bai-viet#chuyen-de-cam-nang";
    }

    @GetMapping("/bai-viet/chuyen-de/{slug}")
    public String guideTopic(@PathVariable("slug") String slug, Model model) {
        var topicPage = articleTopics.findPublished(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var linkedDestinations = crossLinks.resolveDestinations(topicPage.destinationSlugs());
        var linkedSpecialties = crossLinks.resolveSpecialties(
                topicPage.specialtySlugs(), siteContent.findPublished("SPECIALTIES").isPresent());
        var linkedArticles = crossLinks.resolveArticles(topicPage.articleSlugs());
        var sources = topicPage.topicInfo()
                .map(ArticleTopicPage.Topic::sources)
                .orElse(List.of());
        var allTopics = articleTopics.publishedPages();
        var pager = crossLinks.pager(allTopics, topicPage.slug(), ArticleTopicPage::slug);
        var schedule = visits.publishedSchedule().orElse(null);

        model.addAttribute("topicPage", topicPage);
        model.addAttribute("sources", sources);
        model.addAttribute("linkedDestinations", linkedDestinations);
        model.addAttribute("linkedSpecialties", linkedSpecialties);
        model.addAttribute("linkedArticles", linkedArticles);
        model.addAttribute("allTopics", allTopics);
        model.addAttribute("prevTopic", pager.previous());
        model.addAttribute("nextTopic", pager.next());
        model.addAttribute("schedule", schedule);
        model.addAttribute("scheduleLabel", schedule == null ? "" : visits.scheduleLabel(schedule));
        return "editorial/topic";
    }

    @GetMapping("/bai-viet/{slug}")
    public String article(@PathVariable("slug") String slug, Model model) {
        var article = editor.article(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("article", article);
        model.addAttribute("paragraphs", Arrays.stream(article.content().body().split("\\R\\h*\\R"))
                .map(String::strip).filter(paragraph -> !paragraph.isEmpty()).toList());
        model.addAttribute("reading", reading.forArticle(article));
        model.addAttribute("related", editor.related(article));
        return "editorial/article";
    }

    @GetMapping("/{section:bai-viet|thu-vien}/anh/{id}")
    public ResponseEntity<Resource> image(@PathVariable("section") String section, @PathVariable("id") long id) {
        return imageResponse(editor.publicImage(Module.fromPath(section), id));
    }

    @GetMapping("/admin/{section:bai-viet|thu-vien}/anh/{id}")
    public ResponseEntity<Resource> adminImage(@PathVariable("section") String section, @PathVariable("id") long id) {
        return imageResponse(editor.adminImage(Module.fromPath(section), id));
    }

    private static ResponseEntity<Resource> imageResponse(Optional<ImageFile> file) {
        return file.<ResponseEntity<Resource>>map(image -> ResponseEntity.ok()
                        .cacheControl(CacheControl.noStore())
                        .contentType(MediaType.parseMediaType(image.contentType()))
                        .body(image.resource()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
