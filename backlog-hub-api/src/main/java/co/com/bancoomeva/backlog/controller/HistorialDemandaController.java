
package co.com.bancoomeva.backlog.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.demanda.HistorialDemandaResponse;
import co.com.bancoomeva.backlog.service.HistorialDemandaService;

@RestController
@RequestMapping("/api/demanda/solicitudes")
public class HistorialDemandaController {

    private final HistorialDemandaService historialService;

    public HistorialDemandaController(
            HistorialDemandaService historialService) {

        this.historialService = historialService;
    }

    @GetMapping("/{id}/historial")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL',
            'BACKLOG_HUB_EJECUTIVO',
            'BACKLOG_HUB_CONSULTA'
        )
        """)
    public ResponseEntity<HistorialDemandaResponse> consultar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            historialService.consultar(id)
        );
    }
}
