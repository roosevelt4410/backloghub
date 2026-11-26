
package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.com.bancoomeva.backlog.dto.demanda.ActividadConfigResponse;
import co.com.bancoomeva.backlog.model.DemandaActividadConfig;
import co.com.bancoomeva.backlog.repository.DemandaActividadConfigRepository;

@Service
public class ConfiguracionMotorDemandaService {

    private final DemandaActividadConfigRepository repository;

    public ConfiguracionMotorDemandaService(
            DemandaActividadConfigRepository repository) {

        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ActividadConfigResponse> listarActividades() {

        return repository.findByActivoTrueOrderByCodigoAsc()
            .stream()
            .map(this::convertir)
            .toList();
    }

    private ActividadConfigResponse convertir(
            DemandaActividadConfig actividad) {

        return new ActividadConfigResponse(
            actividad.getCodigo(),
            actividad.getNombre(),
            actividad.getResponsableFuncional(),
            actividad.getTipoRegistro(),
            actividad.getHorasSugeridas(),
            actividad.getAnsDiasHabiles(),
            actividad.getPredecesora(),
            actividad.getSeccionWo(),
            actividad.getObligatoria()
        );
    }
}
