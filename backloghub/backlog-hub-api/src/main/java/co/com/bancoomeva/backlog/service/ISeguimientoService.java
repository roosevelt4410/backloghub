package co.com.bancoomeva.backlog.service;

import java.util.List;

import co.com.bancoomeva.backlog.dto.SeguimientoRequest;
import co.com.bancoomeva.backlog.dto.SeguimientoResponse;

public interface ISeguimientoService {

    SeguimientoResponse crear(
        Long iniciativaId,
        SeguimientoRequest request,
        String usuario
    );

    List<SeguimientoResponse>
        listarPorIniciativa(
            Long iniciativaId
        );
}