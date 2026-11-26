package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.IniciativaTalento;

@Repository
public interface IniciativaTalentoRepository
        extends JpaRepository<IniciativaTalento, Long> {

    boolean existsByIniciativaIdAndTalentoIdAndRol(
        Long iniciativaId,
        Long talentoId,
        String rol
    );

    List<IniciativaTalento>
        findByTalentoId(
            Long talentoId
        );

    List<IniciativaTalento>
        findByIniciativaId(
            Long iniciativaId
        );

    List<IniciativaTalento>
        findByIniciativaIdAndRol(
            Long iniciativaId,
            String rol
        );

    List<IniciativaTalento>
        findByRol(
            String rol
        );

    List<IniciativaTalento>
        findByIniciativaSprint(
            String sprint
        );

    List<IniciativaTalento>
        findByTalentoIdAndIniciativaSprint(
            Long talentoId,
            String sprint
        );
}