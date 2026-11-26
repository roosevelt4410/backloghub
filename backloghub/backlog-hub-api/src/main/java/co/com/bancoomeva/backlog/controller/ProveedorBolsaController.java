
package co.com.bancoomeva.backlog.controller;

import java.security.Principal;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.dto.proveedor.ProveedorRequests;
import co.com.bancoomeva.backlog.dto.proveedor.ProveedorResponses;
import co.com.bancoomeva.backlog.service.ProveedorBolsaService;

@RestController
@RequestMapping("/api/proveedores/bolsas")
public class ProveedorBolsaController {

    private final ProveedorBolsaService service;

    public ProveedorBolsaController(ProveedorBolsaService service) {
        this.service = service;
    }

    // =========================================
    // BOLSAS
    // =========================================

    @GetMapping
    public List<ProveedorResponses.Bolsa> listar(
            @RequestParam(required = false) Long proveedorId) {

        if (proveedorId != null) {
            return service.listarPorProveedor(proveedorId);
        }

        return service.listar();
    }

    @GetMapping("/{id}")
    public ProveedorResponses.Bolsa obtener(
            @PathVariable Long id) {

        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProveedorResponses.Bolsa crear(
            @Valid @RequestBody ProveedorRequests.Bolsa request) {

        return service.guardarBolsa(null, request);
    }

    @PutMapping("/{id}")
    public ProveedorResponses.Bolsa actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProveedorRequests.Bolsa request) {

        return service.guardarBolsa(id, request);
    }

    @PatchMapping("/{id}/estado")
    public ProveedorResponses.Bolsa cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ProveedorRequests.Estado request) {

        return service.cambiarEstadoBolsa(id, request);
    }

    // =========================================
    // TARIFAS
    // =========================================

    @GetMapping("/{bolsaId}/tarifas")
    public List<ProveedorResponses.Tarifa> listarTarifas(
            @PathVariable Long bolsaId) {

        return service.listarTarifas(bolsaId);
    }

    @PostMapping("/{bolsaId}/tarifas")
    @ResponseStatus(HttpStatus.CREATED)
    public ProveedorResponses.Tarifa crearTarifa(
            @PathVariable Long bolsaId,
            @Valid @RequestBody ProveedorRequests.Tarifa request) {

        return service.guardarTarifa(bolsaId, null, request);
    }

    @PutMapping("/{bolsaId}/tarifas/{tarifaId}")
    public ProveedorResponses.Tarifa actualizarTarifa(
            @PathVariable Long bolsaId,
            @PathVariable Long tarifaId,
            @Valid @RequestBody ProveedorRequests.Tarifa request) {

        return service.guardarTarifa(bolsaId, tarifaId, request);
    }

    // =========================================
    // EJECUCIONES
    // =========================================

    @GetMapping("/{bolsaId}/ejecuciones")
    public List<ProveedorResponses.Ejecucion> listarEjecuciones(
            @PathVariable Long bolsaId) {

        return service.listarEjecuciones(bolsaId);
    }


@PostMapping("/{bolsaId}/ejecuciones")
@ResponseStatus(HttpStatus.CREATED)
public ProveedorResponses.Ejecucion registrarEjecucion(
        @PathVariable Long bolsaId,
        @Valid @RequestBody ProveedorRequests.Ejecucion request,
        Principal principal) {

    System.out.println("========== REGISTRAR EJECUCION ==========");
    System.out.println("Bolsa URL: " + bolsaId);
    System.out.println("Bolsa JSON: " + request.bolsaId());
    System.out.println("Iniciativa: " + request.iniciativaId());
    System.out.println("Fecha: " + request.fechaEjecucion());
    System.out.println("Horas: " + request.horasEjecutadas());
    System.out.println("Tarifa perfil ID: " + request.tarifaPerfilId());
    System.out.println("Usuario autenticado: "
            + (principal != null
                    ? principal.getName()
                    : "SIN PRINCIPAL"));

    if (principal == null
            || principal.getName() == null
            || principal.getName().isBlank()) {

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuario no autenticado"
        );
    }

    if (!bolsaId.equals(request.bolsaId())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La bolsa de la URL no coincide con la solicitud"
        );
    }

    System.out.println("Validaciones del controller superadas");

    ProveedorResponses.Ejecucion resultado =
            service.registrarEjecucion(
                    request,
                    principal.getName()
            );

    System.out.println("Ejecucion registrada correctamente");

    return resultado;
}


    // =========================================
    // RESUMEN Y DETALLE
    // =========================================

    @GetMapping("/{bolsaId}/resumen")
    public ProveedorResponses.ResumenBolsa obtenerResumen(
            @PathVariable Long bolsaId) {

        return service.obtenerResumen(bolsaId);
    }

    @GetMapping("/{bolsaId}/detalle")
    public ProveedorResponses.DetalleBolsa obtenerDetalle(
            @PathVariable Long bolsaId) {

        return service.obtenerDetalle(bolsaId);
    }
}
