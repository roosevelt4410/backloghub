package co.com.bancoomeva.backlog.dto.planificacion;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.*;

public final class PlanificacionRequests {
    private PlanificacionRequests() {}

    public record Ciclo(
        @NotBlank @Size(max = 30) String codigo,
        @NotBlank @Size(max = 120) String nombre,
        @NotNull LocalDate fechaInicio,
        @NotNull LocalDate fechaFin,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal porcentajeReserva,
        @NotNull @DecimalMin("0.01") @DecimalMax("24.00") BigDecimal horasProductivasDia,
        @NotBlank @Pattern(regexp = "PLANEADO|ACTIVO|CERRADO") String estado,
        @Size(max = 1000) String observacion,
        @Size(max = 120) String creadoPor
    ) {}

    public record Sprint(
        @NotNull @Positive Long proveedorId,
        @Positive Long bolsaId,
        @NotBlank @Size(max = 120) String nombre,
        @NotNull LocalDate fechaInicio,
        @NotNull LocalDate fechaFin,
        @NotNull @DecimalMin("0.00") BigDecimal horasCapacidad,
        @NotNull @DecimalMin("0.00") BigDecimal horasComprometidas,
        @NotBlank @Pattern(regexp = "PLANEADO|ACTIVO|CERRADO") String estado
    ) {}

    public record Wo(
        @NotNull @Positive Long iniciativaId,
        @Positive Long sprintId,
        @NotNull @DecimalMin("0.00") BigDecimal horasEstimadas,
        @Size(max = 1000) String observacion
    ) {}

    public record Ausencia(
        @NotNull @Positive Long talentoId,
        @NotBlank @Size(max = 40) String tipo,
        @NotNull LocalDate fechaInicio,
        @NotNull LocalDate fechaFin,
        @NotNull @DecimalMin("0.00") BigDecimal horasAusencia,
        @Size(max = 1000) String observacion
    ) {}
}
