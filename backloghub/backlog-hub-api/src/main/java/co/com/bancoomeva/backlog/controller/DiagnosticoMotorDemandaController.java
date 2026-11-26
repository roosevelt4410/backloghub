
package co.com.bancoomeva.backlog.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.service.DiagnosticoMotorDemandaService;
import co.com.bancoomeva.backlog.service.DiagnosticoMotorDemandaService.DiagnosticoResponse;

@RestController
@RequestMapping("/api/demanda/diagnostico")
public class DiagnosticoMotorDemandaController {

    private final DiagnosticoMotorDemandaService diagnosticoService;

    public DiagnosticoMotorDemandaController(
            DiagnosticoMotorDemandaService diagnosticoService) {
        this.diagnosticoService = diagnosticoService;
    }

    /**
     * Diagnostico de solo lectura del flujo de una iniciativa.
     * El acceso por iniciativa debe limitarse adicionalmente en la
     * configuracion de seguridad o mediante autorizacion por frente/rol.
     */
    @GetMapping("/{iniciativaId}")
    public ResponseEntity<DiagnosticoResponse> diagnosticar(
            @PathVariable Long iniciativaId,
            Principal principal) {

        if (principal == null || principal.getName() == null
                || principal.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Se requiere un usuario autenticado"
            );
        }

        DiagnosticoResponse respuesta =
                diagnosticoService.diagnosticar(iniciativaId);

        return ResponseEntity.ok(respuesta);
    }
}
