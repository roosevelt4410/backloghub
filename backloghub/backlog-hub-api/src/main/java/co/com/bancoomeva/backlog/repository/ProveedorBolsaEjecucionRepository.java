
package co.com.bancoomeva.backlog.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.ProveedorBolsaEjecucion;

@Repository
public interface ProveedorBolsaEjecucionRepository
        extends JpaRepository<ProveedorBolsaEjecucion, Long> {

    List<ProveedorBolsaEjecucion> findByBolsaIdOrderByFechaEjecucionDesc(
            Long bolsaId
    );

    List<ProveedorBolsaEjecucion> findByIniciativaIdOrderByFechaEjecucionDesc(
            Long iniciativaId
    );

    List<ProveedorBolsaEjecucion> findByBolsaIdAndIniciativaId(
            Long bolsaId,
            Long iniciativaId
    );

    boolean existsByBolsaId(Long bolsaId);

    @Query("""
        SELECT COALESCE(SUM(e.horasEjecutadas), 0)
        FROM ProveedorBolsaEjecucion e
        WHERE e.bolsaId = :bolsaId
    """)
    BigDecimal sumarHorasEjecutadas(
            @Param("bolsaId") Long bolsaId
    );

    @Query("""
        SELECT COALESCE(SUM(e.valorEjecutado), 0)
        FROM ProveedorBolsaEjecucion e
        WHERE e.bolsaId = :bolsaId
    """)
    BigDecimal sumarValorEjecutado(
            @Param("bolsaId") Long bolsaId
    );

    @Query("""
        SELECT COALESCE(SUM(e.horasEjecutadas), 0)
        FROM ProveedorBolsaEjecucion e
        WHERE e.bolsaId = :bolsaId
          AND e.iniciativaId = :iniciativaId
    """)
    BigDecimal sumarHorasPorIniciativa(
            @Param("bolsaId") Long bolsaId,
            @Param("iniciativaId") Long iniciativaId
    );
}
