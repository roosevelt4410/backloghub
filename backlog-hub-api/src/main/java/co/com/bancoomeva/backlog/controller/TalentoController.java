package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.model.Talento;
import co.com.bancoomeva.backlog.service.ITalentoService;

@RestController
@RequestMapping("/api/talentos")
@CrossOrigin(origins = "http://localhost:4200")
public class TalentoController {

    private final ITalentoService talentoService;

    public TalentoController(
        ITalentoService talentoService
    ) {
        this.talentoService = talentoService;
    }

    @GetMapping
    public ResponseEntity<List<Talento>> listar() {

        return ResponseEntity.ok(
            talentoService.listar()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Talento> buscar(
        @PathVariable Long id
    ) {

        return ResponseEntity.ok(
            talentoService.buscarPorId(id)
        );
    }

    @GetMapping("/activos")
    public ResponseEntity<List<Talento>> listarActivos() {

        return ResponseEntity.ok(
            talentoService.listarActivos()
        );
    }

    @GetMapping("/rol/{rol}")
    public ResponseEntity<List<Talento>> listarPorRol(
        @PathVariable String rol
    ) {

        return ResponseEntity.ok(
            talentoService.listarPorRol(rol)
        );
    }

    @PostMapping
    public ResponseEntity<Talento> crear(
        @RequestBody Talento talento
    ) {

        Talento creado =
            talentoService.crear(talento);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Talento> actualizar(
        @PathVariable Long id,
        @RequestBody Talento talento
    ) {

        return ResponseEntity.ok(
            talentoService.actualizar(
                id,
                talento
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
        @PathVariable Long id
    ) {

        talentoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/debug-auth")
    public ResponseEntity<?> debugAuth(
            org.springframework.security.core.Authentication authentication
    ) {

        return ResponseEntity.ok(
            java.util.Map.of(
                "username",
                authentication != null
                    ? authentication.getName()
                    : "SIN_AUTENTICACION",

                "authenticated",
                authentication != null
                    && authentication.isAuthenticated(),

                "authorities",
                authentication != null
                    ? authentication.getAuthorities()
                        .stream()
                        .map(
                            org.springframework.security.core.GrantedAuthority
                                ::getAuthority
                        )
                        .toList()
                    : java.util.List.of()
            )
        );
    }
}