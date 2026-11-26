package co.com.bancoomeva.backlog.service;

import java.util.List;

import co.com.bancoomeva.backlog.model.EsfuerzoIniciativa;

public interface IEsfuerzoIniciativaService {

    List<EsfuerzoIniciativa> listar();

    EsfuerzoIniciativa buscarPorId(
        Long id
    );

    List<EsfuerzoIniciativa>
        listarPorTalento(
            Long talentoId
        );

    List<EsfuerzoIniciativa>
        listarPorIniciativa(
            Long iniciativaId
        );

    List<EsfuerzoIniciativa>
        listarPorRol(
            String rol
        );

    List<EsfuerzoIniciativa>
        listarPorTalentoYSprint(
            Long talentoId,
            String sprint
        );

    EsfuerzoIniciativa crear(
        Long iniciativaId,
        Long talentoId,
        EsfuerzoIniciativa esfuerzo
    );

    EsfuerzoIniciativa actualizar(
        Long id,
        EsfuerzoIniciativa esfuerzo
    );

    void eliminar(Long id);
}