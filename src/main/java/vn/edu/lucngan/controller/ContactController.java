package vn.edu.lucngan.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.edu.lucngan.dto.ContactForm;
import vn.edu.lucngan.service.ContactService;

@Controller
public class ContactController {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContactController.class);
    private final ContactService contacts;

    public ContactController(ContactService contacts) {
        this.contacts = contacts;
    }

    @GetMapping("/lien-he")
    public String page(Model model) {
        model.addAttribute("form", ContactForm.empty());
        return render(model, contacts.available());
    }

    @PostMapping("/lien-he")
    public String submit(@Valid @ModelAttribute("form") ContactForm form, BindingResult errors,
                         Model model, RedirectAttributes redirect) {
        if (!contacts.available()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        if (!errors.hasErrors()) {
            try {
                contacts.submit(form);
                redirect.addFlashAttribute("contactSent", true);
                return "redirect:/lien-he#bieu-mau";
            } catch (ContactService.InvalidField invalid) {
                errors.rejectValue(invalid.field(), "contact.invalid", invalid.getMessage());
            } catch (DataAccessException failure) {
                LOGGER.warn("Could not save a contact message: {}", failure.getClass().getSimpleName());
                errors.reject("contact.store", "Chưa gửi được tin nhắn. Hãy thử lại.");
            }
        }
        return render(model, true);
    }

    private String render(Model model, boolean ready) {
        model.addAttribute("info", contacts.info());
        model.addAttribute("ready", ready);
        return "contact/index";
    }
}
