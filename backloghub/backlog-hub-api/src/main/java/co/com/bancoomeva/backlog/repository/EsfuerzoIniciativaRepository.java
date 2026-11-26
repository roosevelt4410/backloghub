package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.EsfuerzoIniciativa;

@Repository
public interface EsfuerzoIniciativaRepository
        extends JpaRepository<EsfuerzoIniciativa, Long> {

    List<EsfuerzoIniciativa>
        findByTalentoId(Long talentoId);

    List<EsfuerzoIniciativa>
        findByIniciativaId(Long iniciativaId);

    List<EsfuerzoIniciativa>
        findByRol(String rol);

    List<EsfuerzoIniciativa>
        findByTalentoIdAndIniciativaSprint(
            Long talentoId,
            String sprint
        );

    // =========================================================
    // ESFUERZOS DE TODO UN SPRINT
    // =========================================================

    List<EsfuerzoIniciativa>
        findByIniciativaSprintIgnoreCase(
            String sprint
        );

    // =========================================================
    // ESFUERZOS DE UN ROL EN UN SPRINT
    // =========================================================

    List<EsfuerzoIniciativa>
        findByRolIgnoreCaseAndIniciativaSprintIgnoreCase(
            String rol,
            String sprint
        );
}