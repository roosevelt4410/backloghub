package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.com.bancoomeva.backlog.model.ActividadIniciativa;
import co.com.bancoomeva.backlog.model.ActividadRol;
import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.model.Talento;
import co.com.bancoomeva.backlog.repository.ActividadIniciativaRepository;
import co.com.bancoomeva.backlog.repository.ActividadRolRepository;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;
import co.com.bancoomeva.backlog.repository.TalentoRepository;

@Service
public class ActividadIniciativaService
        implements IActividadIniciativaService {

    private final ActividadIniciativaRepository repository;
    private final IniciativaRepository iniciativaRepository;
    private final TalentoRepository talentoRepository;
    private final ActividadRolRepository actividadRolRepository;

    public ActividadIniciativaService(
        ActividadIniciativaRepository repository,
        IniciativaRepository iniciativaRepository,
        TalentoRepository talentoRepository,
        ActividadRolRepository actividadRolRepository
    ) {
        this.repository = repository;
        this.iniciativaRepository = iniciativaRepository;
        this.talentoRepository = talentoRepository;
        this.actividadRolRepository = actividadRolRepository;
    }

    @Override
    public List<ActividadIniciativa> listarPorIniciativa(
        Long iniciativaId
    ) {
        return repository.findByIniciativaId(iniciativaId);
    }

    @Override
    public List<ActividadIniciativa> listarPorTalento(
        Long talentoId
    ) {
        return repository.findByTalentoId(talentoId);
    }

    @Override
    public List<ActividadIniciativa> listarPorTalentoYSprint(
        Long talentoId,
        String sprint
    ) {
        return repository
            .findByTalentoIdAndIniciativaSprintIgnoreCase(
                talentoId,
                sprint
            );
    }

    @Override
    @Transactional
    public ActividadIniciativa crear(
        Long iniciativaId,
        Long talentoId,
        Long actividadRolId,
        ActividadIniciativa datos
    ) {

        Iniciativa iniciativa = iniciativaRepository
            .findById(iniciativaId)
            .orElseThrow(() ->
                new RuntimeException(
                    "No existe la iniciativa " + iniciativaId
                )
            );

        Talento talento = talentoRepository
            .findById(talentoId)
            .orElseThrow(() ->
                new RuntimeException(
                    "No existe el talento " + talentoId
                )
            );

        ActividadRol actividad = actividadRolRepository
            .findById(actividadRolId)
            .orElseThrow(() ->
                new RuntimeException(
                    "No existe la actividad " + actividadRolId
                )
            );

        if (!talento.getRol().equalsIgnoreCase(
                actividad.getRol()
        )) {
            throw new RuntimeException(
                "La actividad corresponde al rol "
                + actividad.getRol()
                + " pero el talento tiene el rol "
                + talento.getRol()
            );
        }

        boolean existe = repository
            .existsByIniciativaIdAndTalentoIdAndActividadRolId(
                iniciativaId,
                talentoId,
                actividadRolId
            );

        if (existe) {
            throw new RuntimeException(
                "La actividad ya está asignada a este talento "
                + "en la iniciativa"
            );
        }

        datos.setId(null);
        datos.setIniciativa(iniciativa);
        datos.setTalento(talento);
        datos.setActividadRol(actividad);

        if (datos.getHorasEstimadas() == null) {
            datos.setHorasEstimadas(
                new java.math.BigDecimal(
                    actividad.getHorasEstimadas()
                )
            );
        }

        if (datos.getEstado() == null
                || datos.getEstado().isBlank()) {
            datos.setEstado("PENDIENTE");
        }

        return repository.save(datos);
    }

    @Override
    @Transactional
    public ActividadIniciativa actualizar(
        Long id,
        ActividadIniciativa datos
    ) {

        ActividadIniciativa actual = repository
            .findById(id)
            .orElseThrow(() ->
                new RuntimeException(
                    "No existe la actividad asignada " + id
                )
            );

        if (datos.getHorasEstimadas() != null) {
            actual.setHorasEstimadas(
                datos.getHorasEstimadas()
            );
        }

        actual.setHorasReales(
            datos.getHorasReales()
        );

        if (datos.getEstado() != null) {
            actual.setEstado(datos.getEstado());
        }

        actual.setObservacion(
            datos.getObservacion()
        );

        return repository.save(actual);
    }

    @Override
    public void eliminar(Long id) {

        ActividadIniciativa actual = repository
            .findById(id)
            .orElseThrow(() ->
                new RuntimeException(
                    "No existe la actividad asignada " + id
                )
            );

        repository.delete(actual);
    }
}