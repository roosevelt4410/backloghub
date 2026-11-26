
package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import co.com.bancoomeva.backlog.model.Iniciativa;

import jakarta.persistence.LockModeType;

@Repository
public interface IniciativaRepository
        extends JpaRepository<Iniciativa, Long> {

    // =========================================================
    // CONSULTAS EXISTENTES
    // =========================================================

    Optional<Iniciativa> findByNumero(Integer numero);

    boolean existsByNumero(Integer numero);

    List<Iniciativa> findBySprintIgnoreCase(String sprint);

    // =========================================================
    // BLOQUEO TRANSACCIONAL POR INICIATIVA
    // =========================================================

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT i
        FROM Iniciativa i
        WHERE i.id = :iniciativaId
        """)
    Optional<Iniciativa> bloquearPorId(
            @Param("iniciativaId") Long iniciativaId
    );

    // =========================================================
    // GENERACION AUTOMATICA DE WO
    // =========================================================

    @Query(
        value = """
            SELECT nextval(
                'sch_qa_backloghub.iniciativas_wo_seq'
            )
            """,
        nativeQuery = true
    )
    Long obtenerSiguienteConsecutivoWo();

    // =========================================================
    // CONSULTAS EXISTENTES POR NOMBRE
    // =========================================================

    @Query("""
        SELECT i
        FROM Iniciativa i
        WHERE LOWER(TRIM(i.ingenieroSoluciones)) =
              LOWER(TRIM(:responsable))
        ORDER BY i.id DESC
        """)
    List<Iniciativa> buscarPorIngenieroSoluciones(
            @Param("responsable") String responsable
    );

    @Query("""
        SELECT i
        FROM Iniciativa i
        WHERE LOWER(TRIM(i.ingenieroSoluciones)) =
              LOWER(TRIM(:responsable))
           OR LOWER(TRIM(i.ingenieroRequerimientos)) =
              LOWER(TRIM(:responsable))
           OR LOWER(TRIM(i.expertoTecnico)) =
              LOWER(TRIM(:responsable))
           OR LOWER(TRIM(i.projectLead)) =
              LOWER(TRIM(:responsable))
           OR LOWER(TRIM(i.expertoFuncional)) =
              LOWER(TRIM(:responsable))
        ORDER BY i.id DESC
        """)
    List<Iniciativa> buscarIniciativasAsignadas(
            @Param("responsable") String responsable
    );

    // =========================================================
    // MI TRABAJO - INGENIERO DE SOLUCIONES
    // =========================================================
    //
    // Resuelve:
    //
    // JWT.username
    //     -> usuario_backlog.usuario_red
    //     -> usuario_backlog_alias.nombre_responsable
    //     -> iniciativas.ingeniero_soluciones
    //
    // Solo considera usuarios y alias activos.
    // =========================================================

    @Query(
        value = """
            SELECT DISTINCT i.*
            FROM sch_qa_backloghub.iniciativas i
            INNER JOIN sch_qa_backloghub.usuario_backlog_alias a
                ON LOWER(TRIM(i.ingeniero_soluciones)) =
                   LOWER(TRIM(a.nombre_responsable))
            INNER JOIN sch_qa_backloghub.usuario_backlog u
                ON u.id = a.usuario_backlog_id
            WHERE LOWER(TRIM(u.usuario_red)) =
                  LOWER(TRIM(:username))
              AND u.activo = TRUE
              AND a.activo = TRUE
            ORDER BY i.id DESC
            """,
        nativeQuery = true
    )
    List<Iniciativa> buscarMisIniciativasPorUsuarioRed(
            @Param("username") String username
    );

    // =========================================================
    // MI TRABAJO - TODAS LAS ASIGNACIONES
    // =========================================================
    //
    // Incluye participacion como:
    //
    // - Ingeniero de soluciones
    // - Ingeniero de requerimientos
    // - Experto tecnico
    // - Project Lead
    // - Experto funcional
    //
    // Se utiliza DISTINCT para evitar duplicados cuando
    // un usuario aparece en varios roles de la iniciativa.
    // =========================================================

    @Query(
        value = """
            SELECT DISTINCT i.*
            FROM sch_qa_backloghub.iniciativas i
            INNER JOIN sch_qa_backloghub.usuario_backlog_alias a
                ON (
                    LOWER(TRIM(i.ingeniero_soluciones)) =
                    LOWER(TRIM(a.nombre_responsable))

                    OR LOWER(TRIM(i.ingeniero_requerimientos)) =
                       LOWER(TRIM(a.nombre_responsable))

                    OR LOWER(TRIM(i.experto_tecnico)) =
                       LOWER(TRIM(a.nombre_responsable))

                    OR LOWER(TRIM(i.project_lead)) =
                       LOWER(TRIM(a.nombre_responsable))

                    OR LOWER(TRIM(i.experto_funcional)) =
                       LOWER(TRIM(a.nombre_responsable))
                )
            INNER JOIN sch_qa_backloghub.usuario_backlog u
                ON u.id = a.usuario_backlog_id
            WHERE LOWER(TRIM(u.usuario_red)) =
                  LOWER(TRIM(:username))
              AND u.activo = TRUE
              AND a.activo = TRUE
            ORDER BY i.id DESC
            """,
        nativeQuery = true
    )
    List<Iniciativa> buscarAsignadasPorUsuarioRed(
            @Param("username") String username
    );
}
