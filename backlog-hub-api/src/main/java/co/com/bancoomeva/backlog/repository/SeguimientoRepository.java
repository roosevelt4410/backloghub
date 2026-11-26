package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import co.com.bancoomeva.backlog.model.Seguimiento;

public interface SeguimientoRepository
    extends JpaRepository<Seguimiento, Long> {

    List<Seguimiento>
        findByIniciativaIdOrderByCreatedAtDesc(
            Long iniciativaId
        );

    List<Seguimiento>
        findByEtapaIniciativaIdOrderByCreatedAtDesc(
            Long etapaIniciativaId
        );
}