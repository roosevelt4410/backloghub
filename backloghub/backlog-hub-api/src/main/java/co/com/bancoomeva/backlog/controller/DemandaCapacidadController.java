package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.DemandaCapacidadRolDTO;
import co.com.bancoomeva.backlog.service.DemandaCapacidadService;

@RestController
@RequestMapping("/api/demanda-capacidad")
@CrossOrigin(origins = "http://localhost:4200")
public class DemandaCapacidadController {

    private final DemandaCapacidadService
        demandaCapacidadService;

    public DemandaCapacidadController(
        DemandaCapacidadService demandaCapacidadService
    ) {
        this.demandaCapacidadService =
            demandaCapacidadService;
    }

    @GetMapping("/periodo/{periodo}")
    public ResponseEntity<
        List<DemandaCapacidadRolDTO>
    > obtenerPorPeriodo(
        @PathVariable String periodo
    ) {

        return ResponseEntity.ok(
            demandaCapacidadService
                .obtenerPorPeriodo(
                    periodo
                )
        );
    }
}