
package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.com.bancoomeva.backlog.model.DemandaAsignacionIniciativa;

import jakarta.persistence.LockModeType;

public interface DemandaAsignacionIniciativaRepository
        extends JpaRepository<DemandaAsignacionIniciativa, Long> {

    // =====================================================
    // LISTAR ASIGNACIONES ACTIVAS POR INICIATIVA
    // =====================================================

    List<DemandaAsignacionIniciativa>
        findBySolicitudIdAndActivoTrue(
                Long solicitudId
        );

    // =====================================================
    // CONSULTAR ASIGNACION ACTIVA POR CARGO
    // =====================================================

    Optional<DemandaAsignacionIniciativa>
        findBySolicitudIdAndCargoFuncionalIgnoreCaseAndActivoTrue(
                Long solicitudId,
                String cargoFuncional
        );

    // =====================================================
    // CONSULTAR RESPONSABLE ACTIVO NORMALIZANDO ESPACIOS
    // =====================================================

    @Query("""
        SELECT a
        FROM DemandaAsignacionIniciativa a
        WHERE a.solicitudId = :solicitudId
          AND LOWER(TRIM(a.cargoFuncional)) =
              LOWER(TRIM(:cargo))
          AND a.activo = true
    """)
    Optional<DemandaAsignacionIniciativa> buscarAsignacionActiva(
            @Param("solicitudId") Long solicitudId,
            @Param("cargo") String cargo
    );

    // =====================================================
    // BLOQUEAR ASIGNACION ACTIVA PARA ACTUALIZACION
    // =====================================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a
        FROM DemandaAsignacionIniciativa a
        WHERE a.solicitudId = :solicitudId
          AND LOWER(TRIM(a.cargoFuncional)) =
              LOWER(TRIM(:cargo))
          AND a.activo = true
    """)
    Optional<DemandaAsignacionIniciativa>
        bloquearAsignacionActiva(
                @Param("solicitudId") Long solicitudId,
                @Param("cargo") String cargo
        );

    // =====================================================
    // CONSULTAR HISTORIAL DE ASIGNACIONES
    // =====================================================

    List<DemandaAsignacionIniciativa>
        findBySolicitudIdOrderByFechaAsignacionDesc(
                Long solicitudId
        );

    // =====================================================
    // NUEVO: BUSCAR ASIGNACIONES ACTIVAS POR CARGO EQUIVALENTE
    // =====================================================
    // Para Ingenieros de Soluciones se consideran equivalentes:
    // - Ing. Soluciones
    // - Ingeniero de Soluciones
    //
    // Para los demás cargos se mantiene la comparación
    // normalizada existente.
    //
    // Se retorna una lista para detectar registros duplicados
    // preexistentes sin provocar NonUniqueResultException.
    // =====================================================

    @Query("""
        SELECT a
        FROM DemandaAsignacionIniciativa a
        WHERE a.solicitudId = :solicitudId
          AND a.activo = true
          AND (
              (
                  LOWER(TRIM(:cargo)) IN (
                      'ing. soluciones',
                      'ingeniero de soluciones'
                  )
                  AND LOWER(TRIM(a.cargoFuncional)) IN (
                      'ing. soluciones',
                      'ingeniero de soluciones'
                  )
              )
              OR
              (
                  LOWER(TRIM(:cargo)) NOT IN (
                      'ing. soluciones',
                      'ingeniero de soluciones'
                  )
                  AND LOWER(TRIM(a.cargoFuncional)) =
                      LOWER(TRIM(:cargo))
              )
          )
        ORDER BY a.id
    """)
    List<DemandaAsignacionIniciativa>
        buscarAsignacionesActivasEquivalentes(
                @Param("solicitudId") Long solicitudId,
                @Param("cargo") String cargo
        );

    // =====================================================
    // NUEVO: BLOQUEAR ASIGNACIONES ACTIVAS EQUIVALENTES
    // =====================================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a
        FROM DemandaAsignacionIniciativa a
        WHERE a.solicitudId = :solicitudId
          AND a.activo = true
          AND (
              (
                  LOWER(TRIM(:cargo)) IN (
                      'ing. soluciones',
                      'ingeniero de soluciones'
                  )
                  AND LOWER(TRIM(a.cargoFuncional)) IN (
                      'ing. soluciones',
                      'ingeniero de soluciones'
                  )
              )
              OR
              (
                  LOWER(TRIM(:cargo)) NOT IN (
                      'ing. soluciones',
                      'ingeniero de soluciones'
                  )
                  AND LOWER(TRIM(a.cargoFuncional)) =
                      LOWER(TRIM(:cargo))
              )
          )
        ORDER BY a.id
    """)
    List<DemandaAsignacionIniciativa>
        bloquearAsignacionesActivasEquivalentes(
                @Param("solicitudId") Long solicitudId,
                @Param("cargo") String cargo
        );
}
