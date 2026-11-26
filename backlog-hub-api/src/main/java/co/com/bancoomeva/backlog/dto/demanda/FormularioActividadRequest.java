package co.com.bancoomeva.backlog.dto.demanda;

import java.util.Map;
import jakarta.validation.constraints.NotNull;

public record FormularioActividadRequest(@NotNull Map<String, Object> valores) {}
