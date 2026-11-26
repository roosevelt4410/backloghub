
package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.ProveedorBolsaTarifa;

@Repository
public interface ProveedorBolsaTarifaRepository
        extends JpaRepository<ProveedorBolsaTarifa, Long> {

    List<ProveedorBolsaTarifa> findByBolsaIdOrderByPerfilAsc(
            Long bolsaId
    );

    List<ProveedorBolsaTarifa> findByBolsaIdAndActivoTrueOrderByPerfilAsc(
            Long bolsaId
    );

    Optional<ProveedorBolsaTarifa> findByBolsaIdAndPerfil(
            Long bolsaId,
            String perfil
    );

    boolean existsByBolsaIdAndPerfil(
            Long bolsaId,
            String perfil
    );

    boolean existsByBolsaIdAndPerfilAndIdNot(
            Long bolsaId,
            String perfil,
            Long id
    );
}
