package vn.edu.lucngan.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import vn.edu.lucngan.service.DestinationCatalog;
import vn.edu.lucngan.service.DestinationEditor;
import vn.edu.lucngan.service.LocalImageStorage;

@Controller
public class DestinationPhotoController {
    private final DestinationCatalog catalog;
    private final DestinationEditor editor;
    private final LocalImageStorage images;

    public DestinationPhotoController(DestinationCatalog catalog, DestinationEditor editor, LocalImageStorage images) {
        this.catalog = catalog;
        this.editor = editor;
        this.images = images;
    }

    @GetMapping("/dia-diem/{slug}/anh/{photoId}")
    public ResponseEntity<Resource> publicPhoto(@PathVariable("slug") String slug, @PathVariable("photoId") long photoId) {
        return catalog.publicPhoto(slug, photoId)
                .flatMap(photo -> images.read(LocalImageStorage.Folder.DESTINATIONS, photo.asset()))
                .map(DestinationPhotoController::serve).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/admin/dia-diem/{id}/anh/{photoId}")
    public ResponseEntity<Resource> adminPhoto(@PathVariable("id") int id, @PathVariable("photoId") long photoId) {
        if (!editor.available()) {
            return ResponseEntity.notFound().build();
        }
        return editor.uploadedPreview(id, photoId)
                .map(DestinationPhotoController::serve).orElseGet(() -> ResponseEntity.notFound().build());
    }

    private static ResponseEntity<Resource> serve(LocalImageStorage.ImageFile image) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.parseMediaType(image.contentType())).body(image.resource());
    }
}
