
package co.com.bancoomeva.backlog.dto.proveedor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class ProveedorResponses {

    private ProveedorResponses() {
    }

    public record Proveedor(
        Long id,
        String nombre,
        String nit,
        String tipo,
        BigDecimal capacidadSprintReferencia,
        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
    ) {}

    public record Bolsa(
        Long id,
        Long proveedorId,
        String proveedorNombre,
        Long servicioCatalogoValorId,
        String servicioNombre,
        Long direccionId,
        String direccionNombre,
        Long equipoId,
        String equipoNombre,
        String numeroContrato,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        BigDecimal horasContratadas,
        BigDecimal horasEjecutadasIniciales,
        String tipoTarifa,
        BigDecimal tarifaHora,
        Boolean activa,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
    ) {}

    public record Tarifa(
        Long id,
        Long bolsaId,
        String perfil,
        BigDecimal tarifaHora,
        Boolean activo,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
    ) {}

    public record Ejecucion(
        Long id,
        Long bolsaId,
        Long iniciativaId,
        String iniciativaNombre,
        Long tarifaPerfilId,
        String perfil,
        LocalDate fechaEjecucion,
        BigDecimal horasEjecutadas,
        BigDecimal tarifaHoraAplicada,
        BigDecimal valorEjecutado,
        String observacion,
        String registradoPor,
        LocalDateTime fechaCreacion
    ) {}

    public record ResumenBolsa(
        Long bolsaId,
        BigDecimal horasContratadas,
        BigDecimal horasEjecutadasIniciales,
        BigDecimal horasEjecutadasRegistradas,
        BigDecimal horasEjecutadasTotales,
        BigDecimal horasDisponibles,
        BigDecimal porcentajeEjecucion,
        BigDecimal valorEjecutado
    ) {}

    public record DetalleBolsa(
        Bolsa bolsa,
        ResumenBolsa resumen,
        List<Tarifa> tarifas,
        List<Ejecucion> ejecuciones
    ) {}
}
