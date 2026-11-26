package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.Talento;

@Repository
public interface TalentoRepository
        extends JpaRepository<Talento, Long> {

    List<Talento> findByRol(String rol);

    List<Talento> findByActivoTrue();

    Optional<Talento> findByNombreAndRol(
        String nombre,
        String rol
    );

    boolean existsByNombreAndRol(
        String nombre,
        String rol
    );
}