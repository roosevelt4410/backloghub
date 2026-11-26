
package co.com.bancoomeva.backlog.dto.demanda;

import java.util.List;

public record SolicitudDemandaResponse(

    Long iniciativaId,
    String wo,
    String titulo,
    String usuarioSolicitante,
    String estado,
    Integer faseActual,
    String actividadActual,
    List<ActividadResponse> actividades,
    String productOwner,
    String centroCostos,
    List<String> areasIntervienen,
    List<CrearSolicitudDemandaRequest.CriterioAceptacionRequest>
        criteriosAceptacion,
    String criteriosTecnicos,
    String urlPrototipo,
    String frente

) {

    // Constructor compatible con respuestas básicas existentes.
    public SolicitudDemandaResponse(
            Long iniciativaId,
            String wo,
            String titulo,
            String usuarioSolicitante,
            String estado,
            Integer faseActual,
            String actividadActual,
            List<ActividadResponse> actividades) {

        this(
            iniciativaId,
            wo,
            titulo,
            usuarioSolicitante,
            estado,
            faseActual,
            actividadActual,
            actividades,
            null,
            null,
            List.of(),
            List.of(),
            null,
            null,
            null
        );
    }

    // Constructor compatible con respuestas completas existentes.
    public SolicitudDemandaResponse(
            Long iniciativaId,
            String wo,
            String titulo,
            String usuarioSolicitante,
            String estado,
            Integer faseActual,
            String actividadActual,
            List<ActividadResponse> actividades,
            String productOwner,
            String centroCostos,
            List<String> areasIntervienen,
            List<CrearSolicitudDemandaRequest.CriterioAceptacionRequest>
                criteriosAceptacion,
            String criteriosTecnicos,
            String urlPrototipo) {

        this(
            iniciativaId,
            wo,
            titulo,
            usuarioSolicitante,
            estado,
            faseActual,
            actividadActual,
            actividades,
            productOwner,
            centroCostos,
            areasIntervienen,
            criteriosAceptacion,
            criteriosTecnicos,
            urlPrototipo,
            null
        );
    }

    public record ActividadResponse(
        Long id,
        String codigo,
        String nombre,
        String estado,
        String responsable
    ) {
    }
}
