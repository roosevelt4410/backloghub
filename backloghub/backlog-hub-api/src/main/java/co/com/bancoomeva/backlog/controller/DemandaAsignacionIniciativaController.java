
package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.model.DemandaAsignacionIniciativa;
import co.com.bancoomeva.backlog.model.DemandaResponsableFuncional;
import co.com.bancoomeva.backlog.service.DemandaAsignacionIniciativaService;
import co.com.bancoomeva.backlog.service.DemandaResponsableAdminService;

@RestController
@RequestMapping("/api/demanda/solicitudes")
public class DemandaAsignacionIniciativaController {

    private final DemandaAsignacionIniciativaService asignacionService;
    private final DemandaResponsableAdminService responsableAdminService;

    public DemandaAsignacionIniciativaController(
            DemandaAsignacionIniciativaService asignacionService,
            DemandaResponsableAdminService responsableAdminService) {

        this.asignacionService = asignacionService;
        this.responsableAdminService = responsableAdminService;
    }

    // =====================================================
    // DTO DE ASIGNACION
    // =====================================================

    public record AsignacionResponsableRequest(
            String cargoFuncional,
            String username
    ) {}

    // =====================================================
    // DTO DE INGENIERO DISPONIBLE
    // =====================================================

    public record IngenieroDisponibleResponse(
            Long id,
            String username,
            String frente,
            String cargoFuncional
    ) {}

    // =====================================================
    // CONSULTAR HISTORIAL DE ASIGNACIONES
    // =====================================================

    @GetMapping("/{id}/asignaciones")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
        """)
    public ResponseEntity<List<DemandaAsignacionIniciativa>>
            listarAsignaciones(
                    @PathVariable Long id) {

        return ResponseEntity.ok(
                asignacionService.listar(id)
        );
    }

    // =====================================================
    // CONSULTAR RESPONSABLES ACTIVOS
    // =====================================================

    @GetMapping("/{id}/asignaciones/activas")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
        """)
    public ResponseEntity<List<DemandaAsignacionIniciativa>>
            listarAsignacionesActivas(
                    @PathVariable Long id) {

        return ResponseEntity.ok(
                asignacionService.listar(id)
                        .stream()
                        .filter(a -> Boolean.TRUE.equals(a.getActivo()))
                        .toList()
        );
    }

    // =====================================================
    // NUEVO: INGENIEROS DISPONIBLES POR FRENTE
    // =====================================================
    //
    // GET /api/demanda/solicitudes/frentes/{frente}/ingenieros
    //
    // Retorna los ingenieros habilitados para el frente.
    // Se excluyen registros con asignaciones activas
    // en otros frentes.
    //
    // =====================================================

    @GetMapping("/frentes/{frente}/ingenieros")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
        """)
    public ResponseEntity<List<IngenieroDisponibleResponse>>
            listarIngenierosPorFrente(
                    @PathVariable String frente) {

        List<DemandaResponsableFuncional> ingenieros =
                responsableAdminService
                        .listarIngenierosPorFrente(frente);

        List<IngenieroDisponibleResponse> respuesta =
                ingenieros.stream()
                        .filter(r -> r.getUsername() != null
                                && !r.getUsername().isBlank())
                        .map(r -> new IngenieroDisponibleResponse(
                                r.getId(),
                                r.getUsername(),
                                r.getEquipoDestino(),
                                r.getCargoFuncional()
                        ))
                        .toList();

        return ResponseEntity.ok(respuesta);
    }

    // =====================================================
    // ASIGNAR O REASIGNAR RESPONSABLE
    // =====================================================

    @PostMapping("/{id}/asignaciones")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER'
        )
        """)
    public ResponseEntity<DemandaAsignacionIniciativa>
            asignarResponsable(
                    @PathVariable Long id,
                    @RequestBody AsignacionResponsableRequest request) {

        if (request == null) {
            return ResponseEntity.badRequest().build();
        }

        DemandaAsignacionIniciativa asignacion =
                asignacionService.asignar(
                        id,
                        null,
                        request.cargoFuncional(),
                        request.username()
                );

        return ResponseEntity.ok(asignacion);
    }
}
