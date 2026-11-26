package co.com.bancoomeva.backlog.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import co.com.bancoomeva.backlog.model.OrganizacionEquipo;

public interface OrganizacionEquipoRepository extends JpaRepository<OrganizacionEquipo, Long> {
    List<OrganizacionEquipo> findByDireccionIdOrderByNombreAsc(Long direccionId);
}
