package vn.edu.lucngan.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;
import vn.edu.lucngan.service.AboutPageService;

@Controller
public class AboutController {
    private final AboutPageService about;

    public AboutController(AboutPageService about) {
        this.about = about;
    }

    @GetMapping("/gioi-thieu")
    public String page(Model model) {
        var view = about.publishedPage().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("about", view);
        return "about/index";
    }
}
