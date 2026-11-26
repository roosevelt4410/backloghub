package co.com.bancoomeva.backlog.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.service.IAsignacionTalentoService;

@RestController
@RequestMapping("/api/asignaciones-talento")
@CrossOrigin(origins = "http://localhost:4200")
public class AsignacionTalentoController {

    private final IAsignacionTalentoService asignacionTalentoService;

    public AsignacionTalentoController(
            IAsignacionTalentoService asignacionTalentoService
    ) {
        this.asignacionTalentoService = asignacionTalentoService;
    }

    // =========================================================
    // SINCRONIZAR ASIGNACIONES DE TALENTO
    //
    // Lee los responsables registrados en las iniciativas
    // y genera/actualiza las relaciones iniciativa_talento.
    //
    // ADMIN
    // GESTOR
    //
    // POST /api/asignaciones-talento/sincronizar
    // =========================================================

    @PreAuthorize(
        "hasAnyRole('ADMIN', 'GESTOR')"
    )
    @PostMapping("/sincronizar")
    public ResponseEntity<Map<String, Object>> sincronizar() {

        int cambios =
            asignacionTalentoService
                .sincronizarAsignaciones();

        return ResponseEntity.ok(
            Map.of(
                "mensaje",
                "Sincronización de asignaciones completada.",
                "cambios",
                cambios
            )
        );
    }
    
    @PostMapping("/sincronizar/{iniciativaId}")
    public ResponseEntity<?> sincronizarIniciativa(
            @PathVariable Long iniciativaId
    ) {

        int cambios =
            asignacionTalentoService
                .sincronizarIniciativaPorId(iniciativaId);

        return ResponseEntity.ok(
            java.util.Map.of(
                "iniciativaId", iniciativaId,
                "cambios", cambios,
                "mensaje",
                "Sincronización finalizada correctamente"
            )
        );
    }
}