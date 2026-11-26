
package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.model.DemandaResponsableFuncional;
import co.com.bancoomeva.backlog.service.DemandaResponsableAdminService;

@RestController
@RequestMapping("/api/demanda/admin/responsables")
@PreAuthorize("hasRole('BACKLOG_HUB_ADMIN')")
public class DemandaResponsableAdminController {

    private final DemandaResponsableAdminService service;

    public DemandaResponsableAdminController(
            DemandaResponsableAdminService service) {
        this.service = service;
    }

    // =====================================================
    // DTO DE ENTRADA
    // =====================================================

    public record ResponsableRequest(
            String equipoDestino,
            String cargoFuncional,
            String username
    ) {}

    // =====================================================
    // LISTAR TODOS
    // =====================================================

    @GetMapping
    public ResponseEntity<List<DemandaResponsableFuncional>> listar(
            @RequestParam(required = false) String equipo) {

        if (equipo != null && !equipo.isBlank()) {
            return ResponseEntity.ok(
                    service.listarPorEquipo(equipo)
            );
        }

        return ResponseEntity.ok(service.listar());
    }

    // =====================================================
    // OBTENER POR ID
    // =====================================================

    @GetMapping("/{id}")
    public ResponseEntity<DemandaResponsableFuncional> obtener(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.obtener(id));
    }

    // =====================================================
    // CREAR
    // =====================================================

    @PostMapping
    public ResponseEntity<DemandaResponsableFuncional> crear(
            @RequestBody ResponsableRequest request) {

        if (request == null) {
            return ResponseEntity.badRequest().build();
        }

        DemandaResponsableFuncional creado = service.crear(
                request.equipoDestino(),
                request.cargoFuncional(),
                request.username()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(creado);
    }

    // =====================================================
    // ACTUALIZAR
    // =====================================================

    @PutMapping("/{id}")
    public ResponseEntity<DemandaResponsableFuncional> actualizar(
            @PathVariable Long id,
            @RequestBody ResponsableRequest request) {

        if (request == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(
                service.actualizar(
                        id,
                        request.equipoDestino(),
                        request.cargoFuncional(),
                        request.username()
                )
        );
    }

    // =====================================================
    // ACTIVAR
    // =====================================================

    @PatchMapping("/{id}/activar")
    public ResponseEntity<DemandaResponsableFuncional> activar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.cambiarEstado(id, true)
        );
    }

    // =====================================================
    // DESACTIVAR
    // =====================================================

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<DemandaResponsableFuncional> desactivar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.cambiarEstado(id, false)
        );
    }
}
