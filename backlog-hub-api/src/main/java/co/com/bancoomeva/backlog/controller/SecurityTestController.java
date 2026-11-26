package co.com.bancoomeva.backlog.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/security-test")
public class SecurityTestController {

    @PostMapping
    public ResponseEntity<String> probarJwt() {

        return ResponseEntity.ok(
            "JWT válido. Acceso autorizado."
        );
    }
}