package co.com.bancoomeva.backlog.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.com.bancoomeva.backlog.dto.MetricasBacklogDTO;
import co.com.bancoomeva.backlog.service.MetricasBacklogService;

@RestController
@RequestMapping("/api/metricas-backlog")
@CrossOrigin(origins = "http://localhost:4200")
public class MetricasBacklogController {

    private final MetricasBacklogService
        metricasBacklogService;

    public MetricasBacklogController(
        MetricasBacklogService metricasBacklogService
    ) {
        this.metricasBacklogService =
            metricasBacklogService;
    }

    // =========================================================
    // MÉTRICAS POR SPRINT
    // =========================================================

    @GetMapping("/periodo/{periodo}")
    public ResponseEntity<MetricasBacklogDTO>
        obtenerPorPeriodo(
            @PathVariable String periodo
        ) {

        return ResponseEntity.ok(
            metricasBacklogService
                .obtenerPorPeriodo(
                    periodo
                )
        );
    }
}