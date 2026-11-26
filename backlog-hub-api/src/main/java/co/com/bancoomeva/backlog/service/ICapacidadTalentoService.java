package co.com.bancoomeva.backlog.service;

import java.util.List;

import co.com.bancoomeva.backlog.model.CapacidadTalento;

public interface ICapacidadTalentoService {

    List<CapacidadTalento> listar();

    CapacidadTalento buscarPorId(
        Long id
    );

    List<CapacidadTalento>
        listarPorPeriodo(
            String periodo
        );

    List<CapacidadTalento>
        listarPorTalento(
            Long talentoId
        );

    CapacidadTalento
        buscarPorTalentoYPeriodo(
            Long talentoId,
            String periodo
        );

    CapacidadTalento crear(
        Long talentoId,
        CapacidadTalento capacidad
    );

    CapacidadTalento actualizar(
        Long id,
        CapacidadTalento capacidad
    );

    void eliminar(Long id);
}