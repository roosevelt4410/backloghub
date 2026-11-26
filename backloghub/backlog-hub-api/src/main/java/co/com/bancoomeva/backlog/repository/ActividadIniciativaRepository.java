package co.com.bancoomeva.backlog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.ActividadIniciativa;

@Repository
public interface ActividadIniciativaRepository
        extends JpaRepository<ActividadIniciativa, Long> {

    // =========================================================
    // ACTIVIDADES POR INICIATIVA
    // =========================================================

    List<ActividadIniciativa>
        findByIniciativaId(Long iniciativaId);


    // =========================================================
    // ACTIVIDADES POR TALENTO
    // =========================================================

    List<ActividadIniciativa>
        findByTalentoId(Long talentoId);


    // =========================================================
    // ACTIVIDADES POR TALENTO Y SPRINT
    // =========================================================

    List<ActividadIniciativa>
        findByTalentoIdAndIniciativaSprintIgnoreCase(
            Long talentoId,
            String sprint
        );


    // =========================================================
    // TODAS LAS ACTIVIDADES DE UN SPRINT
    //
    // IMPORTANTE:
    // Este método permite cargar las actividades del periodo
    // una sola vez y luego agruparlas en memoria por talento.
    //
    // Evita hacer una consulta SQL por cada persona.
    // =========================================================

    List<ActividadIniciativa>
        findByIniciativaSprintIgnoreCase(
            String sprint
        );


    // =========================================================
    // VALIDAR ASIGNACIÓN EXISTENTE
    // =========================================================

    boolean existsByIniciativaIdAndTalentoIdAndActividadRolId(
        Long iniciativaId,
        Long talentoId,
        Long actividadRolId
    );
}