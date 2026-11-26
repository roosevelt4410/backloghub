
package co.com.bancoomeva.backlog.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.demanda.CrearSolicitudDemandaRequest;
import co.com.bancoomeva.backlog.dto.demanda.CorregirSolicitudDemandaRequest;
import co.com.bancoomeva.backlog.dto.demanda.DecisionDemandaRequest;
import co.com.bancoomeva.backlog.dto.demanda.SolicitudDemandaResponse;

import co.com.bancoomeva.backlog.service.EvaluacionDemandaService;
import co.com.bancoomeva.backlog.service.SolicitudDemandaService;

@RestController
@RequestMapping("/api/demanda/solicitudes")
public class SolicitudDemandaController {

    // =====================================================
    // SERVICIOS
    // =====================================================

    private final SolicitudDemandaService service;
    private final EvaluacionDemandaService evaluacionService;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public SolicitudDemandaController(
            SolicitudDemandaService service,
            EvaluacionDemandaService evaluacionService) {

        this.service = service;
        this.evaluacionService = evaluacionService;
    }

    // =====================================================
    // CREAR SOLICITUD
    // =====================================================

    @PostMapping
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
        """)
    public ResponseEntity<SolicitudDemandaResponse> crear(
            @RequestBody CrearSolicitudDemandaRequest request,
            Authentication authentication) {

        SolicitudDemandaResponse response = service.crear(
            request,
            authentication.getName()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    // =====================================================
    // CONSULTAR SOLICITUD
    // =====================================================

    @GetMapping("/{id}")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EJECUTIVO',
            'BACKLOG_HUB_CONSULTA'
        )
        """)
    public ResponseEntity<SolicitudDemandaResponse> consultar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            service.consultar(id)
        );
    }

    // =====================================================
    // CORREGIR Y REENVIAR SOLICITUD
    // =====================================================

    @PostMapping("/{id}/corregir-reenviar")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
        """)
    public ResponseEntity<SolicitudDemandaResponse> corregirYReenviar(
            @PathVariable Long id,
            @RequestBody CorregirSolicitudDemandaRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
            service.corregirYReenviar(
                id,
                request,
                authentication.getName()
            )
        );
    }

    // =====================================================
    // FASE 1 - APROBAR ACTIVIDAD 1.2
    // =====================================================

    @PostMapping("/{id}/aprobar")
    @PreAuthorize("hasRole('BACKLOG_HUB_LIDER')")
    public ResponseEntity<SolicitudDemandaResponse> aprobar(
            @PathVariable Long id,
            @RequestBody(required = false) DecisionDemandaRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
            evaluacionService.aprobar(
                id,
                request,
                authentication.getName()
            )
        );
    }

    // =====================================================
    // FASE 1 - DEVOLVER ACTIVIDAD 1.2
    // =====================================================

    @PostMapping("/{id}/devolver")
    @PreAuthorize("hasRole('BACKLOG_HUB_LIDER')")
    public ResponseEntity<SolicitudDemandaResponse> devolver(
            @PathVariable Long id,
            @RequestBody DecisionDemandaRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
            evaluacionService.devolver(
                id,
                request,
                authentication.getName()
            )
        );
    }

    // =====================================================
    // FASE 2 - APROBAR HISTORIA FUNCIONAL (2.5)
    // =====================================================

    @PostMapping("/{id}/actividades/2.5/aprobar")
    @PreAuthorize("hasRole('BACKLOG_HUB_LIDER')")
    public ResponseEntity<SolicitudDemandaResponse>
            aprobarHistoriaFuncional(
                @PathVariable Long id,
                @RequestBody(required = false)
                    DecisionDemandaRequest request,
                Authentication authentication) {

        return ResponseEntity.ok(
            evaluacionService.aprobarHistoriaFuncional(
                id,
                request,
                authentication.getName()
            )
        );
    }

    // =====================================================
    // FASE 2 - DEVOLVER HISTORIA FUNCIONAL (2.5)
    // =====================================================

    @PostMapping("/{id}/actividades/2.5/devolver")
    @PreAuthorize("hasRole('BACKLOG_HUB_LIDER')")
    public ResponseEntity<SolicitudDemandaResponse>
            devolverHistoriaFuncional(
                @PathVariable Long id,
                @RequestBody DecisionDemandaRequest request,
                Authentication authentication) {

        return ResponseEntity.ok(
            evaluacionService.devolverHistoriaFuncional(
                id,
                request,
                authentication.getName()
            )
        );
    }
}
