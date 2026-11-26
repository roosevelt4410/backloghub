package co.com.bancoomeva.backlog.service;

import java.util.List;

import co.com.bancoomeva.backlog.dto.EtapaIniciativaResponse;

public interface IEtapaIniciativaService {

    // =========================================================
    // HISTORIAL COMPLETO DE ETAPAS
    // =========================================================

    List<EtapaIniciativaResponse>
        listarPorIniciativa(
            Long iniciativaId
        );


    // =========================================================
    // ETAPA ACTUAL
    // =========================================================

    EtapaIniciativaResponse
        obtenerEtapaActual(
            Long iniciativaId
        );
}