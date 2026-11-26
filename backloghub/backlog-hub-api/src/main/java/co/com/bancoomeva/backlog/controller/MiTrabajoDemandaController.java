
package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.demanda.MiActividadDemandaResponse;
import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.service.MiTrabajoDemandaService;

@RestController
@RequestMapping("/api/demanda")
public class MiTrabajoDemandaController {

    private final MiTrabajoDemandaService miTrabajoService;

    public MiTrabajoDemandaController(
            MiTrabajoDemandaService miTrabajoService) {

        this.miTrabajoService = miTrabajoService;
    }

    // =========================================================
    // MI TRABAJO - ACTIVIDADES DEL MOTOR DE DEMANDA
    // =========================================================

    @GetMapping("/mis-actividades")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL',
            'BACKLOG_HUB_EJECUTIVO',
            'BACKLOG_HUB_CONSULTA'
        )
        """)
    public ResponseEntity<List<MiActividadDemandaResponse>>
            consultarMisActividades(Authentication authentication) {

        return ResponseEntity.ok(
            miTrabajoService.consultarPendientes(
                authentication.getName()
            )
        );
    }

    // =========================================================
    // MI TRABAJO - INICIATIVAS COMO INGENIERO DE SOLUCIONES
    // =========================================================

    @GetMapping("/mis-iniciativas")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL',
            'BACKLOG_HUB_EJECUTIVO',
            'BACKLOG_HUB_CONSULTA'
        )
        """)
    public ResponseEntity<List<Iniciativa>>
            consultarMisIniciativas(Authentication authentication) {

        return ResponseEntity.ok(
            miTrabajoService.consultarMisIniciativas(
                authentication.getName()
            )
        );
    }

    // =========================================================
    // MI TRABAJO - INICIATIVAS ASIGNADAS EN DIFERENTES ROLES
    // =========================================================

    @GetMapping("/mis-iniciativas/asignadas")
    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL',
            'BACKLOG_HUB_EJECUTIVO',
            'BACKLOG_HUB_CONSULTA'
        )
        """)
    public ResponseEntity<List<Iniciativa>>
            consultarIniciativasAsignadas(Authentication authentication) {

        return ResponseEntity.ok(
            miTrabajoService.consultarIniciativasAsignadas(
                authentication.getName()
            )
        );
    }
}
