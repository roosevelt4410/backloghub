package co.com.bancoomeva.backlog.service;

import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import co.com.bancoomeva.backlog.dto.demanda.FormularioActividadRequest;
import co.com.bancoomeva.backlog.dto.demanda.FormularioActividadResponse;
import co.com.bancoomeva.backlog.model.DemandaActividad;
import co.com.bancoomeva.backlog.model.DemandaActividadFormulario;
import co.com.bancoomeva.backlog.repository.DemandaActividadRepository;
import co.com.bancoomeva.backlog.repository.DemandaActividadFormularioRepository;

@Service
public class FormularioActividadDemandaService {
    private final DemandaActividadRepository actividadRepository;
    private final DemandaActividadFormularioRepository formularioRepository;

    public FormularioActividadDemandaService(
        DemandaActividadRepository actividadRepository,
        DemandaActividadFormularioRepository formularioRepository
    ) {
        this.actividadRepository = actividadRepository;
        this.formularioRepository = formularioRepository;
    }

    @Transactional(readOnly = true)
    public FormularioActividadResponse consultar(Long iniciativaId, Long actividadId) {
        DemandaActividad actividad = obtenerActividad(iniciativaId, actividadId);
        return formularioRepository.findByActividadId(actividadId)
            .map(f -> respuesta(actividad, f))
            .orElseGet(() -> new FormularioActividadResponse(
                actividadId, actividad.getCodigo(), actividad.getEstado(), Map.of(), null, null
            ));
    }

    @Transactional
    public FormularioActividadResponse guardar(
        Long iniciativaId, Long actividadId, FormularioActividadRequest request, String usuario
    ) {
        DemandaActividad actividad = obtenerActividad(iniciativaId, actividadId);
        if (!"PENDIENTE".equalsIgnoreCase(actividad.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La actividad no está pendiente");
        }
        if (actividad.getResponsable() == null ||
            !actividad.getResponsable().equalsIgnoreCase(usuario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No eres el responsable de esta actividad");
        }
        if (request == null || request.valores() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Los valores son obligatorios");
        }
        DemandaActividadFormulario formulario = formularioRepository.findByActividadId(actividadId)
            .orElseGet(() -> {
                DemandaActividadFormulario nuevo = new DemandaActividadFormulario();
                nuevo.setActividad(actividad);
                return nuevo;
            });
        formulario.setDatos(request.valores());
        formulario.setActualizadoPor(usuario);
        formulario.setFechaActualizacion(LocalDateTime.now());
        return respuesta(actividad, formularioRepository.save(formulario));
    }

    private DemandaActividad obtenerActividad(Long iniciativaId, Long actividadId) {
        DemandaActividad actividad = actividadRepository.findById(actividadId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Actividad no encontrada"));
        if (actividad.getFlujo() == null || actividad.getFlujo().getIniciativa() == null ||
            !iniciativaId.equals(actividad.getFlujo().getIniciativa().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La actividad no pertenece a la solicitud");
        }
        return actividad;
    }

    private FormularioActividadResponse respuesta(DemandaActividad actividad, DemandaActividadFormulario f) {
        return new FormularioActividadResponse(
            actividad.getId(), actividad.getCodigo(), actividad.getEstado(),
            f.getDatos(), f.getActualizadoPor(), f.getFechaActualizacion()
        );
    }
}
