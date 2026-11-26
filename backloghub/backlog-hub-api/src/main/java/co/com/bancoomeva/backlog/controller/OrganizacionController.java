package co.com.bancoomeva.backlog.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import co.com.bancoomeva.backlog.dto.organizacion.OrganizacionRequests;
import co.com.bancoomeva.backlog.model.*;
import co.com.bancoomeva.backlog.service.OrganizacionService;

@RestController
@RequestMapping("/api/organizacion")
public class OrganizacionController {
    private final OrganizacionService service;

    public OrganizacionController(OrganizacionService service) {
        this.service = service;
    }

    @GetMapping("/direcciones")
    public List<OrganizacionDireccion> direcciones() { return service.listarDirecciones(); }

    @PostMapping("/direcciones")
    public OrganizacionDireccion crearDireccion(@Valid @RequestBody OrganizacionRequests.Direccion req) {
        return service.guardarDireccion(null, req);
    }

    @PutMapping("/direcciones/{id}")
    public OrganizacionDireccion editarDireccion(@PathVariable Long id, @Valid @RequestBody OrganizacionRequests.Direccion req) {
        return service.guardarDireccion(id, req);
    }

    @GetMapping("/equipos")
    public List<OrganizacionEquipo> equipos(@RequestParam(required = false) Long direccionId) {
        return service.listarEquipos(direccionId);
    }

    @PostMapping("/equipos")
    public OrganizacionEquipo crearEquipo(@Valid @RequestBody OrganizacionRequests.Equipo req) {
        return service.guardarEquipo(null, req);
    }

    @PutMapping("/equipos/{id}")
    public OrganizacionEquipo editarEquipo(@PathVariable Long id, @Valid @RequestBody OrganizacionRequests.Equipo req) {
        return service.guardarEquipo(id, req);
    }

    @GetMapping("/equipos/{equipoId}/integrantes")
    public List<OrganizacionEquipoUsuario> integrantes(@PathVariable Long equipoId) {
        return service.listarIntegrantes(equipoId);
    }

    @PostMapping("/integrantes")
    public OrganizacionEquipoUsuario crearIntegrante(@Valid @RequestBody OrganizacionRequests.Integrante req) {
        return service.guardarIntegrante(null, req);
    }

    @PutMapping("/integrantes/{id}")
    public OrganizacionEquipoUsuario editarIntegrante(@PathVariable Long id, @Valid @RequestBody OrganizacionRequests.Integrante req) {
        return service.guardarIntegrante(id, req);
    }
}
