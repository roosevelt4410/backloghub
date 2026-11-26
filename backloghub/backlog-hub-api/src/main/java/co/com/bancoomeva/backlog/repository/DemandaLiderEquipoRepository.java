
package co.com.bancoomeva.backlog.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.com.bancoomeva.backlog.model.DemandaLiderEquipo;

public interface DemandaLiderEquipoRepository
        extends JpaRepository<DemandaLiderEquipo, Long> {

    // Buscar lider funcional activo del frente.
    Optional<DemandaLiderEquipo>
            findByEquipoDestinoIgnoreCaseAndActivoTrue(
                    String equipoDestino
            );

    // Consultar todos los lideres funcionales activos.
    List<DemandaLiderEquipo> findByActivoTrue();

    // Verificar si un usuario es lider funcional
    // activo de un frente.
    @Query("""
        SELECT COUNT(l) > 0
        FROM DemandaLiderEquipo l
        WHERE LOWER(TRIM(l.equipoDestino)) =
              LOWER(TRIM(:equipo))
          AND LOWER(TRIM(l.username)) =
              LOWER(TRIM(:username))
          AND l.activo = true
        """)
    boolean esLiderActivo(
            @Param("equipo") String equipo,
            @Param("username") String username
    );
}
