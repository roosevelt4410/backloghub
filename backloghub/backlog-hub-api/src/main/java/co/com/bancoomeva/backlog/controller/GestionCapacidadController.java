package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.GestionCapacidadDTO;
import co.com.bancoomeva.backlog.dto.ResumenCapacidadRolDTO;
import co.com.bancoomeva.backlog.service.IGestionCapacidadService;

@RestController
@RequestMapping("/api/gestion-capacidad")
@CrossOrigin(origins = "http://localhost:4200")
public class GestionCapacidadController {

    private final IGestionCapacidadService
        gestionCapacidadService;

    public GestionCapacidadController(
        IGestionCapacidadService gestionCapacidadService
    ) {
        this.gestionCapacidadService =
            gestionCapacidadService;
    }

    // =========================================================
    // DETALLE DEL PERIODO
    // =========================================================

    @GetMapping("/periodo/{periodo}")
    public ResponseEntity<List<GestionCapacidadDTO>>
        obtenerPorPeriodo(
            @PathVariable String periodo
        ) {

        return ResponseEntity.ok(
            gestionCapacidadService
                .obtenerPorPeriodo(periodo)
        );
    }

    // =========================================================
    // DETALLE POR PERSONA
    // =========================================================

    @GetMapping(
        "/talento/{talentoId}/periodo/{periodo}"
    )
    public ResponseEntity<GestionCapacidadDTO>
        obtenerPorTalentoYPeriodo(
            @PathVariable Long talentoId,
            @PathVariable String periodo
        ) {

        return ResponseEntity.ok(
            gestionCapacidadService
                .obtenerPorTalentoYPeriodo(
                    talentoId,
                    periodo
                )
        );
    }

    // =========================================================
    // RESUMEN EJECUTIVO POR ROL
    // =========================================================

    @GetMapping(
        "/periodo/{periodo}/resumen-roles"
    )
    public ResponseEntity<List<ResumenCapacidadRolDTO>>
        obtenerResumenPorRol(
            @PathVariable String periodo
        ) {

        return ResponseEntity.ok(
            gestionCapacidadService
                .obtenerResumenPorRol(
                    periodo
                )
        );
    }
}