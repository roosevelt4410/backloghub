
package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.service.IIniciativaService;

@RestController
@RequestMapping("/api/iniciativas")
public class IniciativaController {

    private final IIniciativaService iniciativaService;

    public IniciativaController(
            IIniciativaService iniciativaService
    ) {
        this.iniciativaService = iniciativaService;
    }

    // =====================================================
    // CONSULTAR INICIATIVAS
    // TODOS LOS ROLES BACKLOG HUB
    // =====================================================

    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EJECUTIVO',
            'BACKLOG_HUB_CONSULTA'
        )
    """)
    @GetMapping
    public ResponseEntity<List<Iniciativa>> listar() {

        return ResponseEntity.ok(
            iniciativaService.listar()
        );
    }

    // =====================================================
    // CONSULTAR INICIATIVA POR ID
    // TODOS LOS ROLES BACKLOG HUB
    // =====================================================

    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EJECUTIVO',
            'BACKLOG_HUB_CONSULTA'
        )
    """)
    @GetMapping("/{id}")
    public ResponseEntity<Iniciativa> buscarPorId(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
            iniciativaService.buscarPorId(id)
        );
    }

    // =====================================================
    // CONSULTAR INICIATIVA POR NÚMERO
    // TODOS LOS ROLES BACKLOG HUB
    // =====================================================

    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL',
            'BACKLOG_HUB_LIDER',
            'BACKLOG_HUB_EJECUTIVO',
            'BACKLOG_HUB_CONSULTA'
        )
    """)
    @GetMapping("/numero/{numero}")
    public ResponseEntity<Iniciativa> buscarPorNumero(
            @PathVariable Integer numero
    ) {

        return ResponseEntity.ok(
            iniciativaService.buscarPorNumero(numero)
        );
    }

    // =====================================================
    // CREAR INICIATIVA
    // ADMIN Y EXPERTO FUNCIONAL
    // =====================================================

    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
    """)
    @PostMapping
    public ResponseEntity<Iniciativa> crear(
            @RequestBody Iniciativa iniciativa
    ) {

        Iniciativa creada =
            iniciativaService.crear(iniciativa);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(creada);
    }

    // =====================================================
    // ACTUALIZAR INICIATIVA
    // ADMIN Y EXPERTO FUNCIONAL
    // =====================================================

    @PreAuthorize("""
        hasAnyRole(
            'BACKLOG_HUB_ADMIN',
            'BACKLOG_HUB_EXPERTO_FUNCIONAL'
        )
    """)
    @PutMapping("/{id}")
    public ResponseEntity<Iniciativa> actualizar(
            @PathVariable Long id,
            @RequestBody Iniciativa iniciativa
    ) {

        return ResponseEntity.ok(
            iniciativaService.actualizar(
                id,
                iniciativa
            )
        );
    }

    // =====================================================
    // ELIMINAR INICIATIVA
    // SOLO ADMIN
    // =====================================================

    @PreAuthorize(
        "hasRole('BACKLOG_HUB_ADMIN')"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id
    ) {

        iniciativaService.eliminar(id);

        return ResponseEntity
            .noContent()
            .build();
    }
}
