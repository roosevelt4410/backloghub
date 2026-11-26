package co.com.bancoomeva.backlog.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import co.com.bancoomeva.backlog.model.OrganizacionDireccion;

public interface OrganizacionDireccionRepository extends JpaRepository<OrganizacionDireccion, Long> {
    List<OrganizacionDireccion> findAllByOrderByNombreAsc();
}
