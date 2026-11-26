
package co.com.bancoomeva.backlog.dto.proveedor;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class ProveedorRequests {

    private ProveedorRequests() {
    }

    public record Proveedor(
        @NotBlank
        String nombre,

        @NotBlank
        String nit,

        @NotBlank
        String tipo,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal capacidadSprintReferencia,

        @NotNull
        Boolean activo
    ) {}

    public record Bolsa(
        @NotNull
        Long proveedorId,

        @NotNull
        Long servicioCatalogoValorId,

        @NotNull
        Long direccionId,

        Long equipoId,

        @Size(max = 255)
        String numeroContrato,

        @NotNull
        LocalDate fechaInicio,

        @NotNull
        LocalDate fechaFin,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal horasContratadas,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal horasEjecutadasIniciales,

        @NotBlank
        String tipoTarifa,

        @DecimalMin("0.0")
        BigDecimal tarifaHora,

        @NotNull
        Boolean activa
    ) {}

    public record Tarifa(
        @NotBlank
        String perfil,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal tarifaHora,

        @NotNull
        Boolean activo
    ) {}

    public record Ejecucion(
        @NotNull
        Long bolsaId,

        @NotNull
        Long iniciativaId,

        Long tarifaPerfilId,

        @NotNull
        LocalDate fechaEjecucion,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal horasEjecutadas,

        String observacion
    ) {}

    public record Estado(
        @NotNull
        Boolean activo
    ) {}
}
