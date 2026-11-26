package co.com.bancoomeva.backlog.dto.organizacion;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public final class OrganizacionRequests {
    private OrganizacionRequests() {}

    public record Direccion(@NotBlank String codigo, @NotBlank String nombre, boolean activo) {}
    public record Equipo(@NotNull Long direccionId, @NotBlank String codigo,
                         @NotBlank String nombre, boolean activo) {}
    public record Integrante(@NotNull Long equipoId, @NotNull Long usuarioId,
                            @NotBlank String rolFuncional,
                            @NotNull @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal dedicacionPorcentaje,
                            boolean activo) {}
}
