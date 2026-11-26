package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.model.CapacidadTalento;
import co.com.bancoomeva.backlog.service.ICapacidadTalentoService;

@RestController
@RequestMapping("/api/capacidades")
@CrossOrigin(origins = "http://localhost:4200")
public class CapacidadTalentoController {

    private final ICapacidadTalentoService capacidadService;

    public CapacidadTalentoController(
        ICapacidadTalentoService capacidadService
    ) {
        this.capacidadService = capacidadService;
    }

    @GetMapping
    public ResponseEntity<List<CapacidadTalento>> listar() {

        return ResponseEntity.ok(
            capacidadService.listar()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CapacidadTalento> buscar(
        @PathVariable Long id
    ) {

        return ResponseEntity.ok(
            capacidadService.buscarPorId(id)
        );
    }

    @GetMapping("/periodo/{periodo}")
    public ResponseEntity<List<CapacidadTalento>> listarPorPeriodo(
        @PathVariable String periodo
    ) {

        return ResponseEntity.ok(
            capacidadService.listarPorPeriodo(periodo)
        );
    }

    @GetMapping("/talento/{talentoId}")
    public ResponseEntity<List<CapacidadTalento>> listarPorTalento(
        @PathVariable Long talentoId
    ) {

        return ResponseEntity.ok(
            capacidadService.listarPorTalento(talentoId)
        );
    }

    @GetMapping("/talento/{talentoId}/periodo/{periodo}")
    public ResponseEntity<CapacidadTalento> buscarPorTalentoYPeriodo(
        @PathVariable Long talentoId,
        @PathVariable String periodo
    ) {

        return ResponseEntity.ok(
            capacidadService.buscarPorTalentoYPeriodo(
                talentoId,
                periodo
            )
        );
    }

    @PostMapping("/talento/{talentoId}")
    public ResponseEntity<CapacidadTalento> crear(
        @PathVariable Long talentoId,
        @RequestBody CapacidadTalento capacidad
    ) {

        CapacidadTalento creada =
            capacidadService.crear(
                talentoId,
                capacidad
            );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CapacidadTalento> actualizar(
        @PathVariable Long id,
        @RequestBody CapacidadTalento capacidad
    ) {

        return ResponseEntity.ok(
            capacidadService.actualizar(
                id,
                capacidad
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
        @PathVariable Long id
    ) {

        capacidadService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}