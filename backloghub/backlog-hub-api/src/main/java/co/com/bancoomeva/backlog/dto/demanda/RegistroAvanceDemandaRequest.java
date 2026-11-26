
package co.com.bancoomeva.backlog.dto.demanda;

import java.math.BigDecimal;

public record RegistroAvanceDemandaRequest(
    String observaciones,
    BigDecimal horasEjecutadas
) {
}