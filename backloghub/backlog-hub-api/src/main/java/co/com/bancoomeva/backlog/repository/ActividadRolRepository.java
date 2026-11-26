package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.ActividadRol;

@Repository
public interface ActividadRolRepository
        extends JpaRepository<ActividadRol, Long> {

    List<ActividadRol> findByRolIgnoreCaseAndActivoTrue(
        String rol
    );

    List<ActividadRol> findByActivoTrueOrderByRolAscNombreAsc();
}