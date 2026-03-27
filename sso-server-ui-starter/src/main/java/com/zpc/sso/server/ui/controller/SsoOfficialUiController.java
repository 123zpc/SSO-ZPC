package com.zpc.sso.server.ui.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SsoOfficialUiController {

    @GetMapping(value = "/login", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<Resource> loginPage() {
        return html("static/login/index.html");
    }

    @GetMapping(value = "/register", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<Resource> registerPage() {
        return html("static/register/index.html");
    }

    @GetMapping(value = "/sso/console", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<Resource> consolePage() {
        return html("static/sso/console/index.html");
    }

    private ResponseEntity<Resource> html(String path) {
        Resource resource = new ClassPathResource(path);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(resource);
    }
}
