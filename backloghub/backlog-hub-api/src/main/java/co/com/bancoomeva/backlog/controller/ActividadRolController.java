package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.com.bancoomeva.backlog.model.ActividadRol;
import co.com.bancoomeva.backlog.service.IActividadRolService;

@RestController
@RequestMapping("/api/actividades-rol")
@CrossOrigin(origins = "http://localhost:4200")
public class ActividadRolController {

    private final IActividadRolService service;

    public ActividadRolController(
        IActividadRolService service
    ) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ActividadRol>> listar() {

        return ResponseEntity.ok(
            service.listar()
        );
    }

    @GetMapping("/rol/{rol}")
    public ResponseEntity<List<ActividadRol>> listarPorRol(
        @PathVariable String rol
    ) {

        return ResponseEntity.ok(
            service.listarPorRol(rol)
        );
    }

    @PostMapping
    public ResponseEntity<ActividadRol> crear(
        @RequestBody ActividadRol actividad
    ) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(service.crear(actividad));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActividadRol> actualizar(
        @PathVariable Long id,
        @RequestBody ActividadRol actividad
    ) {

        return ResponseEntity.ok(
            service.actualizar(id, actividad)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
        @PathVariable Long id
    ) {

        service.eliminar(id);

        return ResponseEntity
            .noContent()
            .build();
    }
}