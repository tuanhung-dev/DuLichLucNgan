package vn.edu.lucngan.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import vn.edu.lucngan.service.LocalImageStorage;
import vn.edu.lucngan.service.SpecialtyEditor;

@Controller
public class SpecialtyPhotoController {
    private final SpecialtyEditor editor;

    public SpecialtyPhotoController(SpecialtyEditor editor) {
        this.editor = editor;
    }

    @GetMapping("/dac-san/anh/{slug}")
    public ResponseEntity<Resource> publicPhoto(@PathVariable("slug") String slug) {
        return editor.publicImage(slug).map(SpecialtyPhotoController::serve)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/admin/dac-san/{id}/anh")
    public ResponseEntity<Resource> adminPhoto(@PathVariable("id") int id) {
        if (!editor.available()) {
            return ResponseEntity.notFound().build();
        }
        return editor.adminImage(id).map(SpecialtyPhotoController::serve)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private static ResponseEntity<Resource> serve(LocalImageStorage.ImageFile image) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(image.contentType())).body(image.resource());
    }
}
