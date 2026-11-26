
package co.com.bancoomeva.backlog.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.com.bancoomeva.backlog.model.OrganizacionEquipo;
import co.com.bancoomeva.backlog.repository.OrganizacionEquipoRepository;

import jakarta.persistence.EntityManager;

@Service
public class OrganizacionResponsableResolverService {

    private final OrganizacionEquipoRepository equipos;
    private final EntityManager em;

    public OrganizacionResponsableResolverService(
            OrganizacionEquipoRepository equipos,
            EntityManager em) {
        this.equipos = equipos;
        this.em = em;
    }

    @Transactional(readOnly = true)
    public Optional<String> resolver(
            String codigoEquipo,
            String cargoFuncional) {

        if (codigoEquipo == null
                || codigoEquipo.isBlank()
                || cargoFuncional == null
                || cargoFuncional.isBlank()) {
            return Optional.empty();
        }

        // Buscar por código estable, no por nombre.
        List<OrganizacionEquipo> encontrados =
                equipos.findAll().stream()
                        .filter(e -> Boolean.TRUE.equals(e.getActivo()))
                        .filter(e -> codigoEquipo.trim()
                                .equalsIgnoreCase(e.getCodigo()))
                        .toList();

        if (encontrados.size() != 1) {
            return Optional.empty();
        }

        Long equipoId = encontrados.get(0).getId();

        @SuppressWarnings("unchecked")
        List<String> usuarios = em.createNativeQuery("""
                SELECT DISTINCT u.usuario_red
                FROM sch_qa_backloghub.organizacion_equipo_usuario eu
                JOIN sch_qa_backloghub.usuario_backlog u
                    ON u.id = eu.usuario_id
                WHERE eu.equipo_id = :equipoId
                  AND eu.activo = true
                  AND u.activo = true
                  AND LOWER(TRIM(eu.rol_funcional)) = :cargo
                  AND u.usuario_red IS NOT NULL
                """, String.class)
                .setParameter("equipoId", equipoId)
                .setParameter(
                        "cargo",
                        cargoFuncional.trim()
                                .toLowerCase(Locale.ROOT))
                .getResultList();

        // Nunca asignar arbitrariamente entre varios usuarios.
        if (usuarios.size() != 1) {
            return Optional.empty();
        }

        String usuario = usuarios.get(0);

        return usuario == null || usuario.isBlank()
                ? Optional.empty()
                : Optional.of(usuario.trim());
    }
}
