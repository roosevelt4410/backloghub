
package co.com.bancoomeva.backlog.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import co.com.bancoomeva.backlog.dto.catalogo.CatalogoRequests;
import co.com.bancoomeva.backlog.model.Catalogo;
import co.com.bancoomeva.backlog.model.CatalogoValor;
import co.com.bancoomeva.backlog.service.CatalogoService;

@RestController
@RequestMapping("/api/catalogos")
public class CatalogoController {

    private final CatalogoService service;

    public CatalogoController(CatalogoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Catalogo> catalogos() {
        return service.listarCatalogos();
    }

    @GetMapping("/{codigo}/valores")
    public List<CatalogoValor> valores(
            @PathVariable String codigo) {

        return service.listarValores(codigo);
    }

    @PostMapping("/{codigo}/valores")
    public CatalogoValor crearValor(
            @PathVariable String codigo,
            @Valid @RequestBody CatalogoRequests.Valor req) {

        return service.guardarValor(codigo, null, req);
    }

    @PutMapping("/{codigo}/valores/{id}")
    public CatalogoValor editarValor(
            @PathVariable String codigo,
            @PathVariable Long id,
            @Valid @RequestBody CatalogoRequests.Valor req) {

        return service.guardarValor(codigo, id, req);
    }

    @PatchMapping("/{codigo}/valores/{id}/estado")
    public CatalogoValor cambiarEstado(
            @PathVariable String codigo,
            @PathVariable Long id,
            @Valid @RequestBody CatalogoRequests.Estado req) {

        return service.cambiarEstado(codigo, id, req);
    }
}
