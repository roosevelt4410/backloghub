package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.SeguimientoRequest;
import co.com.bancoomeva.backlog.dto.SeguimientoResponse;
import co.com.bancoomeva.backlog.service.ISeguimientoService;

@RestController
@RequestMapping("/api/iniciativas/{iniciativaId}/seguimientos")
public class SeguimientoController {

    private final ISeguimientoService
        seguimientoService;


    public SeguimientoController(
        ISeguimientoService seguimientoService
    ) {

        this.seguimientoService =
            seguimientoService;
    }


    // =========================================================
    // LISTAR SEGUIMIENTOS
    // =========================================================

    @PreAuthorize(
        "hasAnyRole('ADMIN', 'GESTOR', 'CONSULTA')"
    )
    @GetMapping
    public ResponseEntity<List<SeguimientoResponse>>
        listar(
            @PathVariable Long iniciativaId
        ) {

        return ResponseEntity.ok(
            seguimientoService
                .listarPorIniciativa(
                    iniciativaId
                )
        );
    }


    // =========================================================
    // CREAR SEGUIMIENTO
    // =========================================================

    @PreAuthorize(
        "hasAnyRole('ADMIN', 'GESTOR')"
    )
    @PostMapping
    public ResponseEntity<SeguimientoResponse>
        crear(
            @PathVariable Long iniciativaId,
            @RequestBody SeguimientoRequest request,
            Authentication authentication
        ) {

        String usuario =
            authentication.getName();


        SeguimientoResponse creado =
            seguimientoService.crear(
                iniciativaId,
                request,
                usuario
            );


        return ResponseEntity
            .status(
                HttpStatus.CREATED
            )
            .body(
                creado
            );
    }
}