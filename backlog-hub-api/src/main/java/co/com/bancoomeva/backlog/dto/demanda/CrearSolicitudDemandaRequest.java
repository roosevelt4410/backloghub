
package co.com.bancoomeva.backlog.dto.demanda;

import java.util.List;

public record CrearSolicitudDemandaRequest(

    String frente,

    String equipoDestino,

    String productOwner,

    String clasificacion,

    String areaSolicitante,

    String centroCostos,

    String aplicativo,

    String titulo,

    String objetivo,

    String justificacion,

    String descripcion,

    List<String> areasIntervienen,

    List<CriterioAceptacionRequest> criteriosAceptacion,

    String criteriosTecnicos,

    String urlPrototipo

) {

    public record CriterioAceptacionRequest(

        String dado,

        String cuando,

        String entonces

    ) {}
}
