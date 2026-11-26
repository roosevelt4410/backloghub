
package co.com.bancoomeva.backlog.dto.demanda;

import java.math.BigDecimal;

public record ActividadConfigResponse(
    String codigo,
    String nombre,
    String responsableFuncional,
    String tipoRegistro,
    BigDecimal horasSugeridas,
    Integer ansDiasHabiles,
    String predecesora,
    String seccionWo,
    Boolean obligatoria
) {
}
