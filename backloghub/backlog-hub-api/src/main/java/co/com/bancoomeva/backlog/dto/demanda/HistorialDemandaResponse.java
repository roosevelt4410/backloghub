
package co.com.bancoomeva.backlog.dto.demanda;

import java.time.LocalDateTime;
import java.util.List;

public record HistorialDemandaResponse(
    Long iniciativaId,
    String wo,
    String titulo,
    String estadoActual,
    Integer faseActual,
    String actividadActual,
    List<ActividadHistorial> historial
) {
    public record ActividadHistorial(
        Long actividadId,
        String codigo,
        String nombre,
        String estado,
        String responsable,
        String decision,
        String observaciones,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaFinalizacion
    ) {
    }
}
