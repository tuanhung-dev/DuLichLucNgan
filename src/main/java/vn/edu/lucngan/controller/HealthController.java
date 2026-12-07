package vn.edu.lucngan.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @RequestMapping(
            value = "/healthz",
            method = {RequestMethod.GET, RequestMethod.HEAD},
            produces = MediaType.TEXT_PLAIN_VALUE
    )
    public ResponseEntity<String> healthz() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body("OK");
    }
}
