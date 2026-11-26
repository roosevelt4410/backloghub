
package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import co.com.bancoomeva.backlog.model.Catalogo;

public interface CatalogoRepository extends JpaRepository<Catalogo, Long> {

    List<Catalogo> findAllByOrderByOrdenAsc();

    Optional<Catalogo> findByCodigo(String codigo);
}
