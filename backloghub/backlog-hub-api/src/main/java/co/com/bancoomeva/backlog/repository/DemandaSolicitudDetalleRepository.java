
package co.com.bancoomeva.backlog.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import co.com.bancoomeva.backlog.model.DemandaSolicitudDetalle;

public interface DemandaSolicitudDetalleRepository
        extends JpaRepository<DemandaSolicitudDetalle, Long> {

    Optional<DemandaSolicitudDetalle> findByIniciativaId(
            Long iniciativaId
    );

    boolean existsByIniciativaId(
            Long iniciativaId
    );
}
