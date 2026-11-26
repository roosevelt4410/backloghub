
package co.com.bancoomeva.backlog.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.com.bancoomeva.backlog.model.DemandaFlujo;

import jakarta.persistence.LockModeType;

public interface DemandaFlujoRepository
        extends JpaRepository<DemandaFlujo, Long> {

    // =====================================================
    // CONSULTAR FLUJO POR INICIATIVA
    // =====================================================

    Optional<DemandaFlujo> findByIniciativaId(
            Long iniciativaId
    );

    // =====================================================
    // VALIDAR EXISTENCIA DEL FLUJO
    // =====================================================

    boolean existsByIniciativaId(
            Long iniciativaId
    );

    // =====================================================
    // BLOQUEAR FLUJO PARA OPERACIONES TRANSACCIONALES
    // =====================================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT f
            FROM DemandaFlujo f
            WHERE f.iniciativa.id = :iniciativaId
            """)
    Optional<DemandaFlujo> bloquearPorIniciativaId(
            @Param("iniciativaId") Long iniciativaId
    );

}
