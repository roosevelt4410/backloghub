
package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import co.com.bancoomeva.backlog.model.CatalogoValor;

public interface CatalogoValorRepository extends JpaRepository<CatalogoValor, Long> {

    List<CatalogoValor> findByCatalogoIdOrderByOrdenAsc(Long catalogoId);

    boolean existsByCatalogoIdAndCodigo(Long catalogoId, String codigo);

    boolean existsByCatalogoIdAndCodigoAndIdNot(
        Long catalogoId,
        String codigo,
        Long id
    );
}
