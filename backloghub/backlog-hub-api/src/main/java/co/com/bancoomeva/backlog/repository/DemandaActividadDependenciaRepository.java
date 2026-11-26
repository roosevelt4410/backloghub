
package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.com.bancoomeva.backlog.model.DemandaActividadDependencia;

public interface DemandaActividadDependenciaRepository
        extends JpaRepository<DemandaActividadDependencia, Long> {

    // Todas las predecesoras de una actividad.
    List<DemandaActividadDependencia>
        findByActividadCodigoOrderByPredecesoraCodigoAsc(
            String actividadCodigo
        );

    // Todas las actividades que dependen de una actividad.
    List<DemandaActividadDependencia>
        findByPredecesoraCodigoOrderByActividadCodigoAsc(
            String predecesoraCodigo
        );

    // Comprobar si existe una dependencia especifica.
    boolean existsByActividadCodigoAndPredecesoraCodigo(
        String actividadCodigo,
        String predecesoraCodigo
    );

    // Consultar codigos de actividades sucesoras sin duplicados.
    @Query("""
        SELECT DISTINCT d.actividadCodigo
        FROM DemandaActividadDependencia d
        WHERE d.predecesoraCodigo = :codigo
        ORDER BY d.actividadCodigo
        """)
    List<String> buscarCodigosSucesores(
        @Param("codigo") String codigo
    );

    // Consultar codigos de predecesoras sin duplicados.
    @Query("""
        SELECT DISTINCT d.predecesoraCodigo
        FROM DemandaActividadDependencia d
        WHERE d.actividadCodigo = :codigo
        ORDER BY d.predecesoraCodigo
        """)
    List<String> buscarCodigosPredecesores(
        @Param("codigo") String codigo
    );
}
