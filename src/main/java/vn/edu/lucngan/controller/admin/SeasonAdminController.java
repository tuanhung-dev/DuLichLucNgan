package vn.edu.lucngan.controller.admin;

import jakarta.validation.Valid;
import java.io.IOException;
import java.security.Principal;
import java.time.LocalDate;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.SeasonBlock;
import vn.edu.lucngan.dto.SeasonGuideSection;
import vn.edu.lucngan.dto.SeasonTopicForm;
import vn.edu.lucngan.dto.SeasonTopicPage;
import vn.edu.lucngan.dto.ContactMessage;
import vn.edu.lucngan.entity.PublicationStatus;
import vn.edu.lucngan.repository.SeasonAdminRepository;
import vn.edu.lucngan.repository.SeasonContentRepository;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.SeasonAdminService;
import vn.edu.lucngan.service.SeasonTopicCatalog;
import vn.edu.lucngan.service.SiteContentEditor;
import vn.edu.lucngan.service.SeasonPhotoService;
import vn.edu.lucngan.service.SpecialtyCatalog;
import vn.edu.lucngan.service.ContactService;

@Controller
@RequestMapping("/admin/mua-vai-chin")
public class SeasonAdminController {
    private static final Logger LOGGER = LoggerFactory.getLogger(SeasonAdminController.class);
    private static final String ROOT = "redirect:/admin/mua-vai-chin";
    private static final int INQUIRIES_PER_PAGE = 25;

    private final SiteContentEditor content;
    private final SeasonContentRepository contentRepository;
    private final SeasonAdminService schedules;
    private final SeasonAdminRepository adminRepository;
    private final SeasonPhotoService photoService;
    private final ContactService contacts;
    private final SeasonTopicCatalog seasonTopics;
    private final DestinationCatalog destinations;
    private final SpecialtyCatalog specialties;

    public SeasonAdminController(SiteContentEditor content, SeasonContentRepository contentRepository,
                                 SeasonAdminService schedules, SeasonAdminRepository adminRepository,
                                 SeasonPhotoService photoService, ContactService contacts,
                                 SeasonTopicCatalog seasonTopics, DestinationCatalog destinations,
                                 SpecialtyCatalog specialties) {
        this.content = content;
        this.contentRepository = contentRepository;
        this.schedules = schedules;
        this.adminRepository = adminRepository;
        this.photoService = photoService;
        this.contacts = contacts;
        this.seasonTopics = seasonTopics;
        this.destinations = destinations;
        this.specialties = specialties;
    }

    @GetMapping
    public String content(@RequestParam(name = "muc", defaultValue = "HERO") SeasonBlock block, Model model) {
        if (!contentRepository.editorAvailable()) {
            return "admin/season/setup";
        }
        var published = content.publicCopy(block.key());
        var draft = content.draft(block.key());
        model.addAttribute("blocks", SeasonBlock.mainBlocks());
        model.addAttribute("guideTopics", SeasonGuideSection.Topic.values());
        model.addAttribute("block", block);
        model.addAttribute("published", published.orElse(null));
        model.addAttribute("hasDraft", draft.isPresent());
        model.addAttribute("editor", draft.orElseGet(() -> published.orElse(block.sample())));
        return "admin/season/content";
    }

    @PostMapping("/noi-dung/{block}/nhap")
    public String draft(@PathVariable("block") SeasonBlock block, @RequestParam("title") String title,
                        @RequestParam("description") String description, RedirectAttributes flash) {
        requireEditor();
        if (title.isBlank() || title.length() > 160 || description.isBlank() || description.length() > 800) {
            flash.addFlashAttribute("error", "Nhập tiêu đề tối đa 160 ký tự và nội dung tối đa 800 ký tự.");
            flash.addFlashAttribute("draftTitle", title.length() <= 160 ? title : null);
            flash.addFlashAttribute("draftDescription", description.length() <= 800 ? description : null);
        } else {
            content.saveDraft(block.key(), title, description);
            flash.addFlashAttribute("notice", "Đã lưu bản nháp.");
        }
        return ROOT + "?muc=" + block.name();
    }

    @PostMapping("/noi-dung/{block}/cong-bo")
    public String publishBlock(@PathVariable("block") SeasonBlock block, RedirectAttributes flash) {
        requireEditor();
        report(flash, content.publishDraft(block.key()), "Đã công bố nội dung.", "Hãy lưu bản nháp trước khi công bố.");
        return ROOT + "?muc=" + block.name();
    }

    @GetMapping("/chuyen-de")
    public String topics(Model model) {
        boolean databaseReady = seasonTopics.databaseReady();
        model.addAttribute("ready", true);
        model.addAttribute("databaseReady", databaseReady);
        model.addAttribute("topics", seasonTopics.allForAdmin());
        return "admin/season/topics";
    }

    @GetMapping("/chuyen-de/{slug}")
    public String editTopic(@PathVariable("slug") String slug, Model model) {
        var topicPage = requireTopicPage(slug);
        populateTopicForm(topicPage, SeasonTopicForm.from(topicPage), model);
        return "admin/season/topic-form";
    }

    @PostMapping("/chuyen-de/{slug}")
    public String saveTopic(@PathVariable("slug") String slug,
                            @Valid @ModelAttribute("form") SeasonTopicForm form,
                            BindingResult errors, Model model, RedirectAttributes flash) {
        var topicPage = requireTopicPage(slug);
        if (!errors.hasErrors()) {
            try {
                seasonTopics.update(slug, form);
                flash.addFlashAttribute("notice", "Đã cập nhật trang thông tin mùa vải.");
                return ROOT + "/chuyen-de/" + slug;
            } catch (IllegalArgumentException failure) {
                errors.reject("topic.invalid", failure.getMessage());
            }
        }
        populateTopicForm(topicPage, form, model);
        return "admin/season/topic-form";
    }

    @GetMapping("/lich")
    public String calendar(@RequestParam(name = "sua", required = false) Integer edit, Model model) {
        requireEditor();
        var rows = adminRepository.schedules();
        model.addAttribute("schedules", rows);
        model.addAttribute("editing", rows.stream().filter(row -> edit != null && row.id() == edit)
                .findFirst().orElse(null));
        return "admin/season/schedules";
    }

    @PostMapping("/lich/lua-chon")
    public String saveSchedule(@RequestParam(name = "id", required = false) Integer id,
                               @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                               @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                               @RequestParam("source") String source, RedirectAttributes flash) {
        requireEditor();
        try {
            schedules.saveSchedule(id, start, end, source);
            flash.addFlashAttribute("notice", "Đã lưu lịch nháp. Chọn Công bố để hiển thị lịch.");
            return ROOT + "/lich";
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            flash.addFlashAttribute("error", "Khoảng ngày này đã tồn tại. Hãy sửa lịch có sẵn.");
        }
        flash.addFlashAttribute("draftStart", start);
        flash.addFlashAttribute("draftEnd", end);
        flash.addFlashAttribute("draftSource", source.length() <= 1500 ? source : "");
        return ROOT + "/lich" + (id == null ? "" : "?sua=" + id);
    }

    @PostMapping("/lich/{id}/trang-thai")
    public String publishSchedule(@PathVariable("id") int id, @RequestParam("published") boolean published,
                                  RedirectAttributes flash) {
        requireEditor();
        report(flash, adminRepository.setSchedulePublished(id, published) > 0,
                published ? "Đã công bố lịch." : "Đã ẩn lịch.", "Lịch đã thay đổi. Hãy tải lại trang.");
        return ROOT + "/lich";
    }

    @GetMapping("/anh")
    public String photos(Model model) {
        requireEditor();
        model.addAttribute("photos", contentRepository.allPhotos());
        return "admin/season/photos";
    }

    @PostMapping("/anh/tai-len")
    public String upload(@RequestParam("file") MultipartFile file, @RequestParam("caption") String caption,
                         @RequestParam("alt") String alt, @RequestParam(name = "source", defaultValue = "") String source,
                         @RequestParam(name = "sortOrder", defaultValue = "40") int sortOrder,
                         @RequestParam(name = "illustration", defaultValue = "false") boolean illustration,
                         RedirectAttributes flash) {
        requireEditor();
        try {
            photoService.upload(file, caption, alt, source, sortOrder, illustration);
            flash.addFlashAttribute("notice", "Đã tải ảnh nháp. Chọn Công bố để đưa ảnh vào thư viện.");
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        } catch (IOException exception) {
            LOGGER.warn("Season image upload could not be stored: {}", exception.getClass().getSimpleName());
            flash.addFlashAttribute("error", "Không lưu được tệp ảnh. Kiểm tra định dạng và quyền ghi thư mục tải lên.");
        }
        return ROOT + "/anh";
    }

    @PostMapping("/anh/{id}/noi-dung")
    public String editPhoto(@PathVariable("id") long id, @RequestParam("caption") String caption,
                            @RequestParam("alt") String alt, @RequestParam(name = "source", defaultValue = "") String source,
                            @RequestParam("sortOrder") int sortOrder,
                            @RequestParam(name = "illustration", defaultValue = "false") boolean illustration,
                            RedirectAttributes flash) {
        requireEditor();
        try {
            report(flash, photoService.edit(id, caption, alt, source, sortOrder, illustration),
                    "Đã cập nhật thông tin ảnh.", "Ảnh đã thay đổi. Hãy tải lại trang.");
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        return ROOT + "/anh";
    }

    @PostMapping("/anh/{id}/trang-thai")
    public String photoStatus(@PathVariable("id") long id, @RequestParam("status") PublicationStatus status,
                              RedirectAttributes flash) {
        requireEditor();
        report(flash, photoService.changeStatus(id, status), "Đã cập nhật trạng thái ảnh.", "Ảnh đã thay đổi. Hãy tải lại trang.");
        return ROOT + "/anh";
    }

    @PostMapping("/anh/{id}/bia")
    public String cover(@PathVariable("id") long id, RedirectAttributes flash) {
        requireEditor();
        try {
            photoService.setCover(id);
            flash.addFlashAttribute("notice", "Đã đổi ảnh bìa.");
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            flash.addFlashAttribute("error", "Ảnh bìa vừa được thay đổi. Hãy tải lại trang và thử lại.");
        }
        return ROOT + "/anh";
    }

    @GetMapping("/tu-van")
    public String inquiries(@RequestParam(name = "loc", defaultValue = "new") String filter,
                            @RequestParam(name = "trang", defaultValue = "1") int page, Model model) {
        requireEditor();
        if (contacts.available()) {
            return "redirect:/admin/lien-he?nguon=SEASON&loc=" + safeFilter(filter) + "&trang=" + Math.max(1, page);
        }
        int pageNumber = Math.max(1, Math.min(page, Integer.MAX_VALUE / INQUIRIES_PER_PAGE));
        var rows = adminRepository.inquiries(filter, (pageNumber - 1) * INQUIRIES_PER_PAGE);
        model.addAttribute("filter", safeFilter(filter));
        model.addAttribute("pageNumber", pageNumber);
        model.addAttribute("hasMore", rows.size() > INQUIRIES_PER_PAGE);
        model.addAttribute("inquiries", rows.stream().limit(INQUIRIES_PER_PAGE).toList());
        return "admin/season/inquiries";
    }

    @PostMapping("/tu-van/{id}/xu-ly")
    public String processInquiry(@PathVariable("id") long id, Principal principal, RedirectAttributes flash) {
        requireEditor();
        if (contacts.available()) {
            report(flash, contacts.process(id, principal.getName(), ContactMessage.Source.SEASON),
                    "Đã đánh dấu xử lý.", "Câu hỏi đã được cập nhật. Hãy tải lại danh sách.");
            return "redirect:/admin/lien-he?nguon=SEASON";
        }
        report(flash, adminRepository.processInquiry(id, principal.getName()) > 0,
                "Đã đánh dấu xử lý.", "Câu hỏi đã được cập nhật. Hãy tải lại danh sách.");
        return ROOT + "/tu-van";
    }

    @PostMapping("/tu-van/{id}/luu-tru")
    public String archiveInquiry(@PathVariable("id") long id,
                                 @RequestParam(name = "loc", defaultValue = "new") String filter,
                                 Principal principal, RedirectAttributes flash) {
        requireEditor();
        if (contacts.available()) {
            report(flash, contacts.archive(id, principal.getName(), ContactMessage.Source.SEASON),
                    "Đã lưu trữ câu hỏi.", "Câu hỏi đã được cập nhật. Hãy tải lại danh sách.");
            return "redirect:/admin/lien-he?nguon=SEASON&loc=" + safeFilter(filter);
        }
        report(flash, adminRepository.archiveInquiry(id) > 0,
                "Đã lưu trữ câu hỏi.", "Câu hỏi đã được cập nhật. Hãy tải lại danh sách.");
        return ROOT + "/tu-van?loc=" + safeFilter(filter);
    }

    private void requireEditor() {
        if (!contentRepository.editorAvailable()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private SeasonTopicPage requireTopicPage(String slug) {
        if (!seasonTopics.databaseReady()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        return seasonTopics.findForAdmin(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void populateTopicForm(SeasonTopicPage topicPage, SeasonTopicForm form, Model model) {
        model.addAttribute("topicPage", topicPage);
        model.addAttribute("form", form);
        model.addAttribute("statuses", PublicationStatus.values());
        model.addAttribute("destinationSuggestions", destinations.browse("", Optional.empty(), 1, 20).items());
        model.addAttribute("specialtySuggestions", specialties.search("", Optional.empty()));
    }

    private static String safeFilter(String filter) {
        return "processed".equals(filter) || "archived".equals(filter) ? filter : "new";
    }

    private static void report(RedirectAttributes flash, boolean success, String ok, String failure) {
        flash.addFlashAttribute(success ? "notice" : "error", success ? ok : failure);
    }
}
