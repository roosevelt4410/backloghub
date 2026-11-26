
package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.demanda.ActividadConfigResponse;
import co.com.bancoomeva.backlog.service.ConfiguracionMotorDemandaService;

@RestController
@RequestMapping("/api/demanda/motor")
public class ConfiguracionMotorDemandaController {

    private final ConfiguracionMotorDemandaService service;

    public ConfiguracionMotorDemandaController(
            ConfiguracionMotorDemandaService service) {

        this.service = service;
    }

    @GetMapping("/actividades")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL',
            'BACKLOG_HUB_EJECUTIVO',
            'BACKLOG_HUB_CONSULTA'
        )
        """)
    public ResponseEntity<List<ActividadConfigResponse>>
            listarActividades() {

        return ResponseEntity.ok(
            service.listarActividades()
        );
    }
}
