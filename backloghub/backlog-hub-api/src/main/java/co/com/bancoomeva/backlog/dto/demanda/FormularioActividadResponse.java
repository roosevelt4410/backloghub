package co.com.bancoomeva.backlog.dto.demanda;

import java.time.LocalDateTime;
import java.util.Map;

public record FormularioActividadResponse(
    Long actividadId,
    String codigoActividad,
    String estadoActividad,
    Map<String, Object> valores,
    String actualizadoPor,
    LocalDateTime fechaActualizacion
) {}
