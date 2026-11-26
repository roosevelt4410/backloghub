package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.model.Epica;
import co.com.bancoomeva.backlog.service.EpicaService;

@RestController
@RequestMapping("/api/epicas")
public class EpicaController {

    private final EpicaService epicaService;

    public EpicaController(
        EpicaService epicaService
    ) {
        this.epicaService = epicaService;
    }

    // =========================================================
    // GET /api/epicas
    // =========================================================

    @GetMapping
    public ResponseEntity<List<Epica>> listarTodas() {

        return ResponseEntity.ok(
            epicaService.listarTodas()
        );
    }

    // =========================================================
    // GET /api/epicas/activas
    // =========================================================

    @GetMapping("/activas")
    public ResponseEntity<List<Epica>> listarActivas() {

        return ResponseEntity.ok(
            epicaService.listarActivas()
        );
    }

    // =========================================================
    // GET /api/epicas/{id}
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<Epica> buscarPorId(
        @PathVariable Long id
    ) {

        return ResponseEntity.ok(
            epicaService.buscarPorId(id)
        );
    }

    // =========================================================
    // POST /api/epicas
    // =========================================================

    @PostMapping
    public ResponseEntity<Epica> crear(
        @RequestBody Epica epica
    ) {

        Epica creada =
            epicaService.crear(epica);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(creada);
    }

    // =========================================================
    // PUT /api/epicas/{id}
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<Epica> actualizar(
        @PathVariable Long id,
        @RequestBody Epica epica
    ) {

        return ResponseEntity.ok(
            epicaService.actualizar(
                id,
                epica
            )
        );
    }
}