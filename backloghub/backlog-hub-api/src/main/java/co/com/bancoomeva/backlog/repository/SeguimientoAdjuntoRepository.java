package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import co.com.bancoomeva.backlog.model.SeguimientoAdjunto;

public interface SeguimientoAdjuntoRepository
    extends JpaRepository<SeguimientoAdjunto, Long> {

    List<SeguimientoAdjunto>
        findBySeguimientoIdOrderByCreatedAtAsc(
            Long seguimientoId
        );
}