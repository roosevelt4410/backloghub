package co.com.bancoomeva.backlog.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import co.com.bancoomeva.backlog.model.DemandaActividadFormulario;

public interface DemandaActividadFormularioRepository extends JpaRepository<DemandaActividadFormulario, Long> {
    Optional<DemandaActividadFormulario> findByActividadId(Long actividadId);
}
