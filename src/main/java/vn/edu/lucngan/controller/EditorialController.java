package vn.edu.lucngan.controller;

import java.util.List;
import java.util.Optional;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import vn.edu.lucngan.dto.EditorialEntry.Module;
import vn.edu.lucngan.service.EditorialReading;
import vn.edu.lucngan.service.EditorialService;
import vn.edu.lucngan.service.LocalImageStorage.ImageFile;
import vn.edu.lucngan.service.SiteContentService;
import vn.edu.lucngan.service.TopicCrossLinkService;

@Controller
public class EditorialController {
    private final EditorialService editor;
    private final EditorialReading reading;
    private final TopicCrossLinkService crossLinks;
    private final SiteContentService siteContent;

    public EditorialController(EditorialService editor, EditorialReading reading,
                               TopicCrossLinkService crossLinks, SiteContentService siteContent) {
        this.editor = editor;
        this.reading = reading;
        this.crossLinks = crossLinks;
        this.siteContent = siteContent;
    }

    @GetMapping("/thu-vien")
    public String browse(@RequestParam(name = "q", defaultValue = "") String query,
                         @RequestParam(name = "chu-de", defaultValue = "") String topicKey,
                         @RequestParam(name = "page", defaultValue = "1") int page, Model model) {
        var module = Module.GALLERY;
        var topic = module.topic(topicKey);
        String search = query.length() <= 120 ? query.strip() : query.substring(0, 120).strip();
        boolean showSeason = siteContent.findPublished("SEASON").isPresent();
        boolean showSpecialties = siteContent.findPublished("SPECIALTIES").isPresent();
        model.addAttribute("editorial", module);
        model.addAttribute("isArticle", false);
        model.addAttribute("showSeason", showSeason);
        model.addAttribute("showSpecialties", showSpecialties);
        boolean overview = search.isEmpty() && topic == null && page <= 1;
        model.addAttribute("overview", overview);
        if (overview) {
            model.addAttribute("groups", editor.topics(module));
        } else {
            model.addAttribute("result", editor.browse(module, search, topic, page));
        }
        if (topic != null && search.isEmpty() && page <= 1) {
            if ("dac-san".equals(topic.key()) || "mua-vai".equals(topic.key())) {
                String slug = "dac-san".equals(topic.key()) ? "mi-chu" : "vai-thieu";
                var associated = crossLinks.resolveSpecialties(List.of(slug), showSpecialties);
                associated.stream().findFirst().ifPresent(item -> model.addAttribute("galleryReading", item));
            }
            model.addAttribute("galleryDestinations", reading.destinationsForGallery(topic));
        }
        model.addAttribute("query", search);
        model.addAttribute("topicKey", topic == null ? "" : topic.key());
        model.addAttribute("selectedTopicLabel", topic == null ? "" : topic.label());
        return "editorial/index";
    }

    @GetMapping("/thu-vien/anh/{id}")
    public ResponseEntity<Resource> image(@PathVariable("id") long id) {
        return imageResponse(editor.publicImage(Module.GALLERY, id));
    }

    @GetMapping("/admin/thu-vien/anh/{id}")
    public ResponseEntity<Resource> adminImage(@PathVariable("id") long id) {
        return imageResponse(editor.adminImage(Module.GALLERY, id));
    }

    private static ResponseEntity<Resource> imageResponse(Optional<ImageFile> file) {
        return file.<ResponseEntity<Resource>>map(image -> ResponseEntity.ok()
                        .cacheControl(CacheControl.noStore())
                        .contentType(MediaType.parseMediaType(image.contentType()))
                        .body(image.resource()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
