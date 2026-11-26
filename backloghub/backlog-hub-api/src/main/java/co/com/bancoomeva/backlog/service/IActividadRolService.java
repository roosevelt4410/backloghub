package co.com.bancoomeva.backlog.service;

import java.util.List;

import co.com.bancoomeva.backlog.model.ActividadRol;

public interface IActividadRolService {

    List<ActividadRol> listar();

    List<ActividadRol> listarPorRol(String rol);

    ActividadRol crear(ActividadRol actividad);

    ActividadRol actualizar(
        Long id,
        ActividadRol actividad
    );

    void eliminar(Long id);
}