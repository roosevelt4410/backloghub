package co.com.bancoomeva.backlog.controller;

import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import co.com.bancoomeva.backlog.dto.planificacion.PlanificacionRequests;
import co.com.bancoomeva.backlog.service.PlanificacionCicloService;

@RestController
@RequestMapping("/api/planificacion/ciclos")
public class PlanificacionCicloController {
    private final PlanificacionCicloService service;

    public PlanificacionCicloController(PlanificacionCicloService service) {
        this.service = service;
    }

    @GetMapping
    public List<Map<String, Object>> listar() { return service.listar(); }

    @GetMapping("/{id}")
    public Map<String, Object> obtener(@PathVariable Long id) { return service.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> crear(@Valid @RequestBody PlanificacionRequests.Ciclo request) {
        return service.guardarCiclo(null, request);
    }

    @PutMapping("/{id}")
    public Map<String, Object> actualizar(@PathVariable Long id, @Valid @RequestBody PlanificacionRequests.Ciclo request) {
        return service.guardarCiclo(id, request);
    }

    @GetMapping("/{id}/sprints")
    public List<Map<String, Object>> listarSprints(@PathVariable Long id) { return service.listarHijos(id, "sprint"); }

    @PostMapping("/{id}/sprints")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> crearSprint(@PathVariable Long id, @Valid @RequestBody PlanificacionRequests.Sprint request) {
        return service.guardarSprint(id, null, request);
    }

    @PutMapping("/{id}/sprints/{sprintId}")
    public Map<String, Object> actualizarSprint(@PathVariable Long id, @PathVariable Long sprintId,
                                                  @Valid @RequestBody PlanificacionRequests.Sprint request) {
        return service.guardarSprint(id, sprintId, request);
    }

    @DeleteMapping("/{id}/sprints/{sprintId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarSprint(@PathVariable Long id, @PathVariable Long sprintId) { service.eliminarHijo(id, sprintId, "sprint"); }

    @GetMapping("/{id}/wo")
    public List<Map<String, Object>> listarWo(@PathVariable Long id) { return service.listarHijos(id, "wo"); }

    @PostMapping("/{id}/wo")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> asignarWo(@PathVariable Long id, @Valid @RequestBody PlanificacionRequests.Wo request) {
        return service.guardarWo(id, null, request);
    }

    @PutMapping("/{id}/wo/{asignacionId}")
    public Map<String, Object> actualizarWo(@PathVariable Long id, @PathVariable Long asignacionId,
                                             @Valid @RequestBody PlanificacionRequests.Wo request) {
        return service.guardarWo(id, asignacionId, request);
    }

    @DeleteMapping("/{id}/wo/{asignacionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarWo(@PathVariable Long id, @PathVariable Long asignacionId) { service.eliminarHijo(id, asignacionId, "wo"); }

    @GetMapping("/{id}/ausencias")
    public List<Map<String, Object>> listarAusencias(@PathVariable Long id) { return service.listarHijos(id, "ausencia"); }

    @PostMapping("/{id}/ausencias")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> crearAusencia(@PathVariable Long id, @Valid @RequestBody PlanificacionRequests.Ausencia request) {
        return service.guardarAusencia(id, null, request);
    }

    @PutMapping("/{id}/ausencias/{ausenciaId}")
    public Map<String, Object> actualizarAusencia(@PathVariable Long id, @PathVariable Long ausenciaId,
                                                   @Valid @RequestBody PlanificacionRequests.Ausencia request) {
        return service.guardarAusencia(id, ausenciaId, request);
    }

    @DeleteMapping("/{id}/ausencias/{ausenciaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarAusencia(@PathVariable Long id, @PathVariable Long ausenciaId) { service.eliminarHijo(id, ausenciaId, "ausencia"); }
}
