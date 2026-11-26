package co.com.bancoomeva.backlog.controller;

import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import co.com.bancoomeva.backlog.service.MotorV3ConsultaService;

@RestController
@RequestMapping("/api/demanda/motor/v3")
@PreAuthorize("hasAnyRole('BACKLOG_HUB_ADMIN','BACKLOG_HUB_LIDER','BACKLOG_HUB_EXPERTO_FUNCIONAL','BACKLOG_HUB_EJECUTIVO','BACKLOG_HUB_CONSULTA')")
public class MotorV3ConsultaController {
    private final MotorV3ConsultaService service;
    public MotorV3ConsultaController(MotorV3ConsultaService service) { this.service=service; }
    @GetMapping("/version")
    public Map<String,Object> version() { return service.vigente(); }
    @GetMapping("/actividades")
    public Map<String,Object> actividades(@RequestParam("clasificacion") String clasificacion, @RequestParam("tamano") String tamano, @RequestParam(value="fase",required=false) Integer fase) {
        return service.actividades(clasificacion,tamano,fase);
    }
}
