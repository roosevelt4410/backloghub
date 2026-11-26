
package co.com.bancoomeva.backlog.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.demanda.DecisionDemandaRequest;
import co.com.bancoomeva.backlog.dto.demanda.RegistroAvanceDemandaRequest;
import co.com.bancoomeva.backlog.dto.demanda.SolicitudDemandaResponse;
import co.com.bancoomeva.backlog.service.EvaluacionDemandaService;
import co.com.bancoomeva.backlog.service.MotorDemandaService;

@RestController
@RequestMapping("/api/demanda/solicitudes")
public class MotorDemandaController {

    private final MotorDemandaService motorService;
    private final EvaluacionDemandaService evaluacionService;

    public MotorDemandaController(
            MotorDemandaService motorService,
            EvaluacionDemandaService evaluacionService) {

        this.motorService = motorService;
        this.evaluacionService = evaluacionService;
    }

    // =====================================================
    // COMPLETAR ACTIVIDAD
    // =====================================================

    @PostMapping("/{id}/actividades/{codigo}/completar")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
        """)
    public ResponseEntity<SolicitudDemandaResponse> completar(
            @PathVariable Long id,
            @PathVariable String codigo,
            @RequestBody RegistroAvanceDemandaRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
            motorService.completar(
                id,
                codigo,
                request,
                authentication.getName()
            )
        );
    }

    // =====================================================
    // APROBAR ACTIVIDAD
    // FASES 3, 4 Y 5
    // =====================================================

    @PostMapping("/{id}/actividades/{codigo}/aprobar")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
        """)
    public ResponseEntity<SolicitudDemandaResponse> aprobar(
            @PathVariable Long id,
            @PathVariable String codigo,
            @RequestBody DecisionDemandaRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
            evaluacionService.aprobarActividad(
                id,
                codigo,
                request,
                authentication.getName()
            )
        );
    }

    // =====================================================
    // DEVOLVER ACTIVIDAD
    // FASES 3, 4 Y 5
    // =====================================================

    @PostMapping("/{id}/actividades/{codigo}/devolver")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
        """)
    public ResponseEntity<SolicitudDemandaResponse> devolver(
            @PathVariable Long id,
            @PathVariable String codigo,
            @RequestBody DecisionDemandaRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
            evaluacionService.devolverActividad(
                id,
                codigo,
                request,
                authentication.getName()
            )
        );
    }
}
