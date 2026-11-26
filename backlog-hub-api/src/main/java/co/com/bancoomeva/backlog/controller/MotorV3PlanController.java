package co.com.bancoomeva.backlog.controller;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import co.com.bancoomeva.backlog.service.MotorV3PlanService;
@RestController
@RequestMapping("/api/demanda/motor/v3/planes")
@PreAuthorize("hasRole('BACKLOG_HUB_ADMIN')")
public class MotorV3PlanController {
    private final MotorV3PlanService service;
    public MotorV3PlanController(MotorV3PlanService service){this.service=service;}
    @PostMapping("/simular") public Map<String,Object> simular(@RequestBody MotorV3PlanService.Solicitud r){return service.simular(r);}
    @PostMapping("/{woId}/generar") public Map<String,Object> generar(@PathVariable("woId") long id,@RequestBody MotorV3PlanService.Solicitud r){return service.generar(id,r);}
    @GetMapping("/{woId}") public Map<String,Object> consultar(@PathVariable("woId") long id){return service.consultar(id);}
}
