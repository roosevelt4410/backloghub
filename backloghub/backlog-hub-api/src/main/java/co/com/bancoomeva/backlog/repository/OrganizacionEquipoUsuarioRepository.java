package co.com.bancoomeva.backlog.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import co.com.bancoomeva.backlog.model.OrganizacionEquipoUsuario;

public interface OrganizacionEquipoUsuarioRepository extends JpaRepository<OrganizacionEquipoUsuario, Long> {
    List<OrganizacionEquipoUsuario> findByEquipoIdOrderByIdAsc(Long equipoId);
}
