
package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.com.bancoomeva.backlog.model.DemandaResponsableFuncional;

public interface DemandaResponsableFuncionalRepository
        extends JpaRepository<DemandaResponsableFuncional, Long> {

    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.equipoDestino)) = LOWER(TRIM(:equipo))
          AND LOWER(TRIM(r.cargoFuncional)) = LOWER(TRIM(:cargo))
          AND r.activo = true
        ORDER BY r.username
    """)
    List<DemandaResponsableFuncional> buscarResponsables(
            @Param("equipo") String equipo,
            @Param("cargo") String cargo
    );

    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.equipoDestino)) = LOWER(TRIM(:equipo))
          AND LOWER(TRIM(r.cargoFuncional)) = LOWER(TRIM(:cargo))
          AND r.activo = true
        ORDER BY r.username
    """)
    List<DemandaResponsableFuncional> buscarActivosPorCargo(
            @Param("equipo") String equipo,
            @Param("cargo") String cargo
    );

    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.equipoDestino)) = LOWER(TRIM(:equipo))
          AND LOWER(TRIM(r.cargoFuncional)) = LOWER(TRIM(:cargo))
          AND r.activo = true
        ORDER BY r.id
    """)
    List<DemandaResponsableFuncional> buscarCandidatos(
            @Param("equipo") String equipo,
            @Param("cargo") String cargo
    );

    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.equipoDestino)) = LOWER(TRIM(:equipo))
          AND LOWER(TRIM(r.cargoFuncional)) = LOWER(TRIM(:cargo))
          AND r.activo = true
    """)
    Optional<DemandaResponsableFuncional> buscarResponsable(
            @Param("equipo") String equipo,
            @Param("cargo") String cargo
    );

    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.equipoDestino)) = LOWER(TRIM(:equipo))
        ORDER BY r.cargoFuncional, r.username
    """)
    List<DemandaResponsableFuncional> buscarPorEquipo(
            @Param("equipo") String equipo
    );

    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.equipoDestino)) = LOWER(TRIM(:equipo))
          AND r.activo = true
        ORDER BY r.cargoFuncional, r.username
    """)
    List<DemandaResponsableFuncional> buscarActivosPorEquipo(
            @Param("equipo") String equipo
    );

    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.username)) = LOWER(TRIM(:username))
          AND r.activo = true
    """)
    List<DemandaResponsableFuncional> buscarPorUsuario(
            @Param("username") String username
    );

    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.equipoDestino)) = LOWER(TRIM(:equipo))
          AND LOWER(TRIM(r.cargoFuncional)) = LOWER(TRIM(:cargo))
          AND LOWER(TRIM(r.username)) = LOWER(TRIM(:username))
          AND r.activo = true
    """)
    Optional<DemandaResponsableFuncional> buscarAsignacionActiva(
            @Param("equipo") String equipo,
            @Param("cargo") String cargo,
            @Param("username") String username
    );

    // =========================================================
    // NUEVO: INGENIEROS DE SOLUCIONES POR FRENTE
    // =========================================================

    /**
     * Consulta los ingenieros de soluciones habilitados
     * para un frente de negocio.
     */
    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.equipoDestino)) = LOWER(TRIM(:frente))
          AND LOWER(TRIM(r.cargoFuncional)) IN (
              'ing. soluciones',
              'ingeniero de soluciones'
          )
          AND r.activo = true
        ORDER BY r.username
    """)
    List<DemandaResponsableFuncional> buscarIngenierosPorFrente(
            @Param("frente") String frente
    );

    /**
     * Consulta todas las asignaciones activas de un
     * ingeniero de soluciones, independientemente del frente.
     *
     * Se utiliza para impedir que un ingeniero quede
     * habilitado simultáneamente en dos frentes.
     */
    @Query("""
        SELECT r
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.username)) = LOWER(TRIM(:username))
          AND LOWER(TRIM(r.cargoFuncional)) IN (
              'ing. soluciones',
              'ingeniero de soluciones'
          )
          AND r.activo = true
        ORDER BY r.equipoDestino
    """)
    List<DemandaResponsableFuncional> buscarFrentesIngeniero(
            @Param("username") String username
    );

    /**
     * Detecta asignaciones activas del ingeniero
     * en un frente diferente al solicitado.
     */
    @Query("""
        SELECT COUNT(r)
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.username)) = LOWER(TRIM(:username))
          AND LOWER(TRIM(r.cargoFuncional)) IN (
              'ing. soluciones',
              'ingeniero de soluciones'
          )
          AND LOWER(TRIM(r.equipoDestino)) <> LOWER(TRIM(:frente))
          AND r.activo = true
    """)
    long contarAsignacionesEnOtrosFrentes(
            @Param("username") String username,
            @Param("frente") String frente
    );

    /**
     * Verifica si un ingeniero está habilitado
     * para el frente solicitado.
     */
    @Query("""
        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
        FROM DemandaResponsableFuncional r
        WHERE LOWER(TRIM(r.username)) = LOWER(TRIM(:username))
          AND LOWER(TRIM(r.equipoDestino)) = LOWER(TRIM(:frente))
          AND LOWER(TRIM(r.cargoFuncional)) IN (
              'ing. soluciones',
              'ingeniero de soluciones'
          )
          AND r.activo = true
    """)
    boolean esIngenieroHabilitadoEnFrente(
            @Param("username") String username,
            @Param("frente") String frente
    );
}
