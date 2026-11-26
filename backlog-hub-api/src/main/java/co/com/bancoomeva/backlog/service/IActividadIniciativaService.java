package co.com.bancoomeva.backlog.service;

import java.util.List;

import co.com.bancoomeva.backlog.model.ActividadIniciativa;

public interface IActividadIniciativaService {

    List<ActividadIniciativa> listarPorIniciativa(
        Long iniciativaId
    );

    List<ActividadIniciativa> listarPorTalento(
        Long talentoId
    );

    List<ActividadIniciativa> listarPorTalentoYSprint(
        Long talentoId,
        String sprint
    );

    ActividadIniciativa crear(
        Long iniciativaId,
        Long talentoId,
        Long actividadRolId,
        ActividadIniciativa datos
    );

    ActividadIniciativa actualizar(
        Long id,
        ActividadIniciativa datos
    );

    void eliminar(Long id);
}