
package co.com.bancoomeva.backlog.dto.demanda;

import java.util.List;

public record CorregirSolicitudDemandaRequest(

    String titulo,

    String descripcion,

    String objetivo,

    String justificacion,

    String productOwner,

    String centroCostos,

    List<String> areasIntervienen,

    List<CrearSolicitudDemandaRequest.CriterioAceptacionRequest>
        criteriosAceptacion,

    String criteriosTecnicos,

    String urlPrototipo

) {
}
