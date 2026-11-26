
package co.com.bancoomeva.backlog.dto.catalogo;

import jakarta.validation.constraints.*;

public final class CatalogoRequests {

    private CatalogoRequests() {}

    public record Valor(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 150)
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 255)
        String nombre,

        @NotNull(message = "El orden es obligatorio")
        @Min(0)
        Integer orden,

        @NotNull(message = "El estado es obligatorio")
        Boolean activo
    ) {}

    public record Estado(
        @NotNull(message = "El estado es obligatorio")
        Boolean activo
    ) {}
}
