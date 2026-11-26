
package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import co.com.bancoomeva.backlog.model.DemandaActividadConfig;

public interface DemandaActividadConfigRepository
        extends JpaRepository<DemandaActividadConfig, Long> {

    // Consultar actividad activa por codigo
    Optional<DemandaActividadConfig>
        findByCodigoAndActivoTrue(String codigo);

    // Consultar catalogo completo de actividades activas
    List<DemandaActividadConfig>
        findByActivoTrueOrderByCodigoAsc();

    // Consultar siguiente actividad por predecesora
    Optional<DemandaActividadConfig>
        findByPredecesoraAndActivoTrue(String predecesora);

    // Consultar actividades activas de una fase
    List<DemandaActividadConfig>
        findByFaseAndActivoTrueOrderByCodigoAsc(Integer fase);
}
