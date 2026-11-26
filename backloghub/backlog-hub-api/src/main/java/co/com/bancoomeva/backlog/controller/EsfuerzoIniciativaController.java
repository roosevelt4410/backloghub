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

import co.com.bancoomeva.backlog.model.EsfuerzoIniciativa;
import co.com.bancoomeva.backlog.service.IEsfuerzoIniciativaService;

@RestController
@RequestMapping("/api/esfuerzos")
@CrossOrigin(origins = "http://localhost:4200")
public class EsfuerzoIniciativaController {

    private final IEsfuerzoIniciativaService esfuerzoService;

    public EsfuerzoIniciativaController(
        IEsfuerzoIniciativaService esfuerzoService
    ) {
        this.esfuerzoService = esfuerzoService;
    }

    @GetMapping
    public ResponseEntity<List<EsfuerzoIniciativa>> listar() {

        return ResponseEntity.ok(
            esfuerzoService.listar()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<EsfuerzoIniciativa> buscar(
        @PathVariable Long id
    ) {

        return ResponseEntity.ok(
            esfuerzoService.buscarPorId(id)
        );
    }

    @GetMapping("/talento/{talentoId}")
    public ResponseEntity<List<EsfuerzoIniciativa>> listarPorTalento(
        @PathVariable Long talentoId
    ) {

        return ResponseEntity.ok(
            esfuerzoService.listarPorTalento(
                talentoId
            )
        );
    }

    @GetMapping("/iniciativa/{iniciativaId}")
    public ResponseEntity<List<EsfuerzoIniciativa>> listarPorIniciativa(
        @PathVariable Long iniciativaId
    ) {

        return ResponseEntity.ok(
            esfuerzoService.listarPorIniciativa(
                iniciativaId
            )
        );
    }

    @GetMapping("/rol/{rol}")
    public ResponseEntity<List<EsfuerzoIniciativa>> listarPorRol(
        @PathVariable String rol
    ) {

        return ResponseEntity.ok(
            esfuerzoService.listarPorRol(rol)
        );
    }

    @GetMapping("/talento/{talentoId}/sprint/{sprint}")
    public ResponseEntity<List<EsfuerzoIniciativa>> listarPorTalentoYSprint(
        @PathVariable Long talentoId,
        @PathVariable String sprint
    ) {

        return ResponseEntity.ok(
            esfuerzoService.listarPorTalentoYSprint(
                talentoId,
                sprint
            )
        );
    }

    @PostMapping(
        "/iniciativa/{iniciativaId}/talento/{talentoId}"
    )
    public ResponseEntity<EsfuerzoIniciativa> crear(
        @PathVariable Long iniciativaId,
        @PathVariable Long talentoId,
        @RequestBody EsfuerzoIniciativa esfuerzo
    ) {

        EsfuerzoIniciativa creado =
            esfuerzoService.crear(
                iniciativaId,
                talentoId,
                esfuerzo
            );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EsfuerzoIniciativa> actualizar(
        @PathVariable Long id,
        @RequestBody EsfuerzoIniciativa esfuerzo
    ) {

        return ResponseEntity.ok(
            esfuerzoService.actualizar(
                id,
                esfuerzo
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
        @PathVariable Long id
    ) {

        esfuerzoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}