package co.com.bancoomeva.backlog.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import co.com.bancoomeva.backlog.dto.demanda.FormularioActividadRequest;
import co.com.bancoomeva.backlog.dto.demanda.FormularioActividadResponse;
import co.com.bancoomeva.backlog.service.FormularioActividadDemandaService;

@RestController
@RequestMapping("/api/demanda/solicitudes/{id}/actividades/{actividadId}/formulario")
public class FormularioActividadDemandaController {
    private final FormularioActividadDemandaService service;

    public FormularioActividadDemandaController(FormularioActividadDemandaService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('BACKLOG_HUB_ADMIN','BACKLOG_HUB_EXPERTO_FUNCIONAL','BACKLOG_HUB_LIDER','BACKLOG_HUB_EJECUTIVO','BACKLOG_HUB_CONSULTA')")
    public ResponseEntity<FormularioActividadResponse> consultar(
        @PathVariable("id") Long iniciativaId,
        @PathVariable Long actividadId
    ) {
        return ResponseEntity.ok(service.consultar(iniciativaId, actividadId));
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('BACKLOG_HUB_ADMIN','BACKLOG_HUB_EXPERTO_FUNCIONAL','BACKLOG_HUB_LIDER')")
    public ResponseEntity<FormularioActividadResponse> guardar(
        @PathVariable("id") Long iniciativaId,
        @PathVariable Long actividadId,
        @Valid @RequestBody FormularioActividadRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(service.guardar(iniciativaId, actividadId, request, authentication.getName()));
    }
}
