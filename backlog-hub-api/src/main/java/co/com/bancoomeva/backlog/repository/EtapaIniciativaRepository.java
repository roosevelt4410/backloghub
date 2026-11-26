package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import co.com.bancoomeva.backlog.model.EtapaIniciativa;

public interface EtapaIniciativaRepository
    extends JpaRepository<EtapaIniciativa, Long> {

    List<EtapaIniciativa>
        findByIniciativaIdOrderByFechaInicioAsc(
            Long iniciativaId
        );

    Optional<EtapaIniciativa>
        findByIniciativaIdAndActivaTrue(
            Long iniciativaId
        );
}