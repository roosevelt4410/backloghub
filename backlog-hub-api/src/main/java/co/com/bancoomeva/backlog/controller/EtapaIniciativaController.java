package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.EtapaIniciativaResponse;
import co.com.bancoomeva.backlog.service.IEtapaIniciativaService;

@RestController
@RequestMapping(
    "/api/iniciativas/{iniciativaId}/etapas"
)
public class EtapaIniciativaController {

    private final IEtapaIniciativaService
        etapaService;


    public EtapaIniciativaController(
        IEtapaIniciativaService etapaService
    ) {

        this.etapaService =
            etapaService;
    }


    // =========================================================
    // HISTORIAL COMPLETO
    //
    // GET /api/iniciativas/1/etapas
    // =========================================================

    @PreAuthorize(
        "hasAnyRole('ADMIN', 'GESTOR', 'CONSULTA')"
    )
    @GetMapping
    public ResponseEntity<
        List<EtapaIniciativaResponse>
    > listar(
        @PathVariable Long iniciativaId
    ) {

        return ResponseEntity.ok(
            etapaService
                .listarPorIniciativa(
                    iniciativaId
                )
        );
    }


    // =========================================================
    // ETAPA ACTUAL
    //
    // GET /api/iniciativas/1/etapas/actual
    // =========================================================

    @PreAuthorize(
        "hasAnyRole('ADMIN', 'GESTOR', 'CONSULTA')"
    )
    @GetMapping("/actual")
    public ResponseEntity<
        EtapaIniciativaResponse
    > obtenerActual(
        @PathVariable Long iniciativaId
    ) {

        return ResponseEntity.ok(
            etapaService
                .obtenerEtapaActual(
                    iniciativaId
                )
        );
    }
}