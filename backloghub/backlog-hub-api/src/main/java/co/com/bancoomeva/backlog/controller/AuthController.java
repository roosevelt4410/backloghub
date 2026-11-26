package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.auth.CurrentUserResponse;
import co.com.bancoomeva.backlog.dto.auth.LoginRequest;
import co.com.bancoomeva.backlog.dto.auth.LoginResponse;
import co.com.bancoomeva.backlog.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(
            AuthService authService
    ) {
        this.authService = authService;
    }

    // =========================================================
    // LOGIN
    // =========================================================

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest loginRequest,
            HttpServletRequest request
    ) {

        LoginResponse response =
            authService.login(
                loginRequest,
                request.getRemoteAddr()
            );

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // USUARIO AUTENTICADO
    // =========================================================

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> obtenerUsuarioActual(
            Authentication authentication
    ) {

        List<String> roles =
            authentication
                .getAuthorities()
                .stream()
                .map(authority ->
                    authority.getAuthority()
                )
                .toList();

        CurrentUserResponse response =
            new CurrentUserResponse(
                authentication.getName(),
                roles
            );

        return ResponseEntity.ok(response);
    }
}