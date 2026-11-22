package vn.edu.lucngan.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import vn.edu.lucngan.service.SeasonPhotoService;

@Controller
public class SeasonPhotoController {
    private final SeasonPhotoService photos;

    public SeasonPhotoController(SeasonPhotoService photos) {
        this.photos = photos;
    }

    @GetMapping("/mua-vai-chin/anh/{id}")
    public ResponseEntity<Resource> publicPhoto(@PathVariable("id") long id) {
        return serve(id, true);
    }

    @GetMapping("/admin/mua-vai-chin/anh/{id}/xem")
    public ResponseEntity<Resource> adminPhoto(@PathVariable("id") long id) {
        return serve(id, false);
    }

    private ResponseEntity<Resource> serve(long id, boolean publishedOnly) {
        return photos.findFile(id, publishedOnly)
                .<ResponseEntity<Resource>>map(photo -> ResponseEntity.ok()
                        .cacheControl(CacheControl.noStore())
                        .contentType(MediaType.parseMediaType(photo.contentType()))
                        .body(photo.resource()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
