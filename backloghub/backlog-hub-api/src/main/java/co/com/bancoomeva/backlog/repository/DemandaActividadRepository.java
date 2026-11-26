
package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.com.bancoomeva.backlog.model.DemandaActividad;

public interface DemandaActividadRepository
        extends JpaRepository<DemandaActividad, Long> {

    // Historial completo del flujo.
    List<DemandaActividad> findByFlujoIdOrderByFechaCreacionAsc(
        Long flujoId
    );

    // Actividades por estado.
    List<DemandaActividad> findByFlujoIdAndEstado(
        Long flujoId,
        String estado
    );

    // Actividades pendientes de un codigo especifico.
    List<DemandaActividad> findByFlujoIdAndCodigoAndEstado(
        Long flujoId,
        String codigo,
        String estado
    );

    // Verificar si ya existe una actividad pendiente.
    boolean existsByFlujoIdAndCodigoAndEstado(
        Long flujoId,
        String codigo,
        String estado
    );

    // Bandeja de actividades pendientes del usuario autenticado.
    // Incluye actividades paralelas y reabiertas.
    @Query("""
        SELECT a
        FROM DemandaActividad a
        JOIN FETCH a.flujo f
        JOIN FETCH f.iniciativa i
        WHERE LOWER(a.responsable) = LOWER(:username)
          AND a.estado = 'PENDIENTE'
        ORDER BY a.fechaCreacion ASC, a.id ASC
        """)
    List<DemandaActividad> buscarMisActividadesPendientes(
        @Param("username") String username
    );

    // Diagnostico: consultar todas las actividades pendientes
    // sin filtrar por usuario.
    // Uso interno para validar responsables y asignaciones.
    @Query("""
        SELECT a
        FROM DemandaActividad a
        JOIN FETCH a.flujo f
        JOIN FETCH f.iniciativa i
        WHERE a.estado = 'PENDIENTE'
        ORDER BY a.fechaCreacion ASC, a.id ASC
        """)
    List<DemandaActividad> buscarTodasLasPendientes();

}
