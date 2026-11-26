
package co.com.bancoomeva.backlog.dto.demanda;

import java.time.LocalDateTime;

public record MiActividadDemandaResponse(
    Long actividadId,
    Long iniciativaId,
    String wo,
    String titulo,
    String equipoDestino,
    String codigoActividad,
    String nombreActividad,
    String estadoActividad,
    String estadoSolicitud,
    String responsable,
    LocalDateTime fechaCreacion
) {
}
