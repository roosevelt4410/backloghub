package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.com.bancoomeva.backlog.model.ActividadIniciativa;
import co.com.bancoomeva.backlog.service.IActividadIniciativaService;

@RestController
@RequestMapping("/api/actividades-iniciativa")
@CrossOrigin(origins = "http://localhost:4200")
public class ActividadIniciativaController {

    private final IActividadIniciativaService service;

    public ActividadIniciativaController(
        IActividadIniciativaService service
    ) {
        this.service = service;
    }

    @GetMapping("/iniciativa/{id}")
    public ResponseEntity<List<ActividadIniciativa>>
        listarPorIniciativa(@PathVariable Long id) {

        return ResponseEntity.ok(
            service.listarPorIniciativa(id)
        );
    }

    @GetMapping("/talento/{id}")
    public ResponseEntity<List<ActividadIniciativa>>
        listarPorTalento(@PathVariable Long id) {

        return ResponseEntity.ok(
            service.listarPorTalento(id)
        );
    }

    @GetMapping("/talento/{id}/sprint/{sprint}")
    public ResponseEntity<List<ActividadIniciativa>>
        listarPorTalentoYSprint(
            @PathVariable Long id,
            @PathVariable String sprint
        ) {

        return ResponseEntity.ok(
            service.listarPorTalentoYSprint(
                id,
                sprint
            )
        );
    }

    @PostMapping(
        "/iniciativa/{iniciativaId}"
        + "/talento/{talentoId}"
        + "/actividad/{actividadRolId}"
    )
    public ResponseEntity<ActividadIniciativa> crear(
        @PathVariable Long iniciativaId,
        @PathVariable Long talentoId,
        @PathVariable Long actividadRolId,
        @RequestBody ActividadIniciativa datos
    ) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                service.crear(
                    iniciativaId,
                    talentoId,
                    actividadRolId,
                    datos
                )
            );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActividadIniciativa> actualizar(
        @PathVariable Long id,
        @RequestBody ActividadIniciativa datos
    ) {

        return ResponseEntity.ok(
            service.actualizar(id, datos)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
        @PathVariable Long id
    ) {

        service.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}