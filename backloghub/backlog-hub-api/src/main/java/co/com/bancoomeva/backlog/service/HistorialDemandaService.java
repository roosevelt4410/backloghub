
package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.dto.demanda.HistorialDemandaResponse;
import co.com.bancoomeva.backlog.dto.demanda.HistorialDemandaResponse.ActividadHistorial;
import co.com.bancoomeva.backlog.model.DemandaFlujo;
import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.repository.DemandaActividadRepository;
import co.com.bancoomeva.backlog.repository.DemandaFlujoRepository;

@Service
public class HistorialDemandaService {

    private final DemandaFlujoRepository flujoRepository;
    private final DemandaActividadRepository actividadRepository;

    public HistorialDemandaService(
            DemandaFlujoRepository flujoRepository,
            DemandaActividadRepository actividadRepository) {

        this.flujoRepository = flujoRepository;
        this.actividadRepository = actividadRepository;
    }

    @Transactional(readOnly = true)
    public HistorialDemandaResponse consultar(Long iniciativaId) {

        DemandaFlujo flujo = flujoRepository
            .findByIniciativaId(iniciativaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No se encontró el flujo de demanda"
            ));

        Iniciativa iniciativa = flujo.getIniciativa();

        List<ActividadHistorial> historial = actividadRepository
            .findByFlujoIdOrderByFechaCreacionAsc(flujo.getId())
            .stream()
            .map(actividad -> new ActividadHistorial(
                actividad.getId(),
                actividad.getCodigo(),
                actividad.getNombre(),
                actividad.getEstado(),
                actividad.getResponsable(),
                actividad.getDecision(),
                actividad.getObservaciones(),
                actividad.getFechaCreacion(),
                actividad.getFechaFinalizacion()
            ))
            .toList();

        return new HistorialDemandaResponse(
            iniciativa.getId(),
            iniciativa.getWo(),
            iniciativa.getNombreWo(),
            flujo.getEstado(),
            flujo.getFaseActual(),
            flujo.getActividadActual(),
            historial
        );
    }
}
