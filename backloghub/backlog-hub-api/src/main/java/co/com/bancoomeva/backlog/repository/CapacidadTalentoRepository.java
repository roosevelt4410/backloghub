package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.CapacidadTalento;

@Repository
public interface CapacidadTalentoRepository
        extends JpaRepository<CapacidadTalento, Long> {

    List<CapacidadTalento> findByPeriodo(String periodo);

    List<CapacidadTalento> findByTalentoId(Long talentoId);

    Optional<CapacidadTalento>
        findByTalentoIdAndPeriodo(
            Long talentoId,
            String periodo
        );
}