package co.com.bancoomeva.backlog.service;

import java.util.List;

import co.com.bancoomeva.backlog.dto.GestionCapacidadDTO;
import co.com.bancoomeva.backlog.dto.ResumenCapacidadRolDTO;

public interface IGestionCapacidadService {

    List<GestionCapacidadDTO> obtenerPorPeriodo(
        String periodo
    );

    GestionCapacidadDTO obtenerPorTalentoYPeriodo(
        Long talentoId,
        String periodo
    );

    List<ResumenCapacidadRolDTO> obtenerResumenPorRol(
        String periodo
    );
}