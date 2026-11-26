
package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.ProveedorBolsaHoras;

@Repository
public interface ProveedorBolsaHorasRepository
        extends JpaRepository<ProveedorBolsaHoras, Long> {

    List<ProveedorBolsaHoras> findAllByOrderByFechaCreacionDesc();

    List<ProveedorBolsaHoras> findByProveedorIdOrderByFechaCreacionDesc(
            Long proveedorId
    );

    List<ProveedorBolsaHoras> findByActivaTrueOrderByFechaCreacionDesc();

    List<ProveedorBolsaHoras> findByDireccionId(
            Long direccionId
    );

    List<ProveedorBolsaHoras> findByEquipoId(
            Long equipoId
    );

    boolean existsByProveedorId(Long proveedorId);
}
