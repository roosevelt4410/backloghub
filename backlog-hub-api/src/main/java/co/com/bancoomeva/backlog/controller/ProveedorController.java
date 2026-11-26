
package co.com.bancoomeva.backlog.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.com.bancoomeva.backlog.dto.proveedor.ProveedorRequests;
import co.com.bancoomeva.backlog.dto.proveedor.ProveedorResponses;
import co.com.bancoomeva.backlog.service.ProveedorService;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {

    private final ProveedorService service;

    public ProveedorController(ProveedorService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProveedorResponses.Proveedor> listar(
            @RequestParam(required = false) Boolean activos) {

        if (Boolean.TRUE.equals(activos)) {
            return service.listarActivos();
        }

        return service.listar();
    }

    @GetMapping("/{id}")
    public ProveedorResponses.Proveedor obtener(
            @PathVariable Long id) {

        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProveedorResponses.Proveedor crear(
            @Valid @RequestBody ProveedorRequests.Proveedor request) {

        return service.guardar(null, request);
    }

    @PutMapping("/{id}")
    public ProveedorResponses.Proveedor actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProveedorRequests.Proveedor request) {

        return service.guardar(id, request);
    }

    @PatchMapping("/{id}/estado")
    public ProveedorResponses.Proveedor cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ProveedorRequests.Estado request) {

        return service.cambiarEstado(id, request);
    }
}
