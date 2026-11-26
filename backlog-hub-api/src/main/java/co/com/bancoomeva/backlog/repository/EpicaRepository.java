package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.Epica;

@Repository
public interface EpicaRepository
        extends JpaRepository<Epica, Long> {

    List<Epica> findAllByOrderByNombreAsc();

    List<Epica> findByEstadoIgnoreCaseOrderByNombreAsc(
        String estado
    );

    Optional<Epica> findByNombreIgnoreCase(
        String nombre
    );

    boolean existsByNombreIgnoreCase(
        String nombre
    );
}