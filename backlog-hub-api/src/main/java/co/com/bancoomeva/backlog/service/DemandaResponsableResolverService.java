
package co.com.bancoomeva.backlog.service;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.model.DemandaActividadConfig;
import co.com.bancoomeva.backlog.model.DemandaResponsableFuncional;
import co.com.bancoomeva.backlog.model.Iniciativa;

import co.com.bancoomeva.backlog.repository.DemandaAsignacionIniciativaRepository;
import co.com.bancoomeva.backlog.repository.DemandaLiderEquipoRepository;
import co.com.bancoomeva.backlog.repository.DemandaResponsableFuncionalRepository;

@Service
public class DemandaResponsableResolverService {

    private final DemandaAsignacionIniciativaRepository asignaciones;
    private final DemandaLiderEquipoRepository lideres;
    private final DemandaResponsableFuncionalRepository responsables;
    private final OrganizacionResponsableResolverService organizacionResolver;

    public DemandaResponsableResolverService(
            DemandaAsignacionIniciativaRepository asignaciones,
            DemandaLiderEquipoRepository lideres,
            DemandaResponsableFuncionalRepository responsables,
            OrganizacionResponsableResolverService organizacionResolver) {

        this.asignaciones = asignaciones;
        this.lideres = lideres;
        this.responsables = responsables;
        this.organizacionResolver = organizacionResolver;
    }

    public String resolver(
            Iniciativa iniciativa,
            DemandaActividadConfig config) {

        // 1. Validar iniciativa y configuración.
        if (iniciativa == null
                || iniciativa.getId() == null
                || config == null) {

            throw conflicto(
                    "Iniciativa o configuración inválida"
            );
        }

        String frente = iniciativa.getFrente();
        String cargo = config.getResponsableFuncional();

        if (frente == null || frente.isBlank()) {
            throw conflicto(
                    "La iniciativa no tiene frente configurado"
            );
        }

        if (cargo == null || cargo.isBlank()) {
            throw conflicto(
                    "La actividad " + config.getCodigo()
                            + " no tiene cargo funcional configurado"
            );
        }

        frente = frente.trim();
        cargo = cargo.trim();

        // 2. Prioridad: asignación explícita por iniciativa.
        var asignacion = asignaciones.buscarAsignacionActiva(
                iniciativa.getId(),
                cargo
        );

        if (asignacion.isPresent()) {

            String usuario = asignacion.get().getUsername();

            if (usuario == null || usuario.isBlank()) {
                throw conflicto(
                        "La asignación activa de " + cargo
                                + " no tiene usuario corporativo"
                );
            }

            usuario = usuario.trim();

            boolean habilitado = responsables
                    .buscarAsignacionActiva(
                            frente,
                            cargo,
                            usuario
                    )
                    .isPresent();

            if (!habilitado && esLiderFuncional(cargo)) {
                habilitado = lideres.esLiderActivo(
                        frente,
                        usuario
                );
            }

            if (!habilitado) {
                throw conflicto(
                        "El usuario " + usuario
                                + " no está habilitado para "
                                + cargo + " en " + frente
                );
            }

            return usuario;
        }

        // 3. Ingenieros: requieren asignación por iniciativa.
        if (esIngenieroVariable(cargo)) {
            return null;
        }

        // 4. Responsables funcionales por frente.
        List<DemandaResponsableFuncional> candidatos =
                responsables.buscarResponsables(
                        frente,
                        cargo
                );

        if (candidatos.size() > 1) {
            throw conflicto(
                    "Existen múltiples responsables activos para "
                            + cargo + " en " + frente
            );
        }

        if (candidatos.size() == 1) {

            String usuario = candidatos.get(0).getUsername();

            if (usuario == null || usuario.isBlank()) {
                throw conflicto(
                        "El responsable de " + cargo
                                + " no tiene usuario corporativo"
                );
            }

            return usuario.trim();
        }

        // 5. Líder Funcional por frente.
        if (esLiderFuncional(cargo)) {

            return lideres
                    .findByEquipoDestinoIgnoreCaseAndActivoTrue(frente)
                    .map(lider -> lider.getUsername())
                    .filter(usuario ->
                            usuario != null && !usuario.isBlank()
                    )
                    .map(String::trim)
                    .orElse(null);
        }

        // 6. Integración con Organización.
        //
        // El servicio está inyectado y disponible.
        //
        // No se utiliza automáticamente iniciativa.getFrente()
        // como equipo organizacional porque un frente de negocio
        // y un equipo interno no necesariamente son equivalentes.
        //
        // Cuando se defina el equipo técnico responsable,
        // se podrá consultar organizacionResolver para obtener
        // un usuario activo con el cargo correspondiente.

        // 7. Sin responsable válido.
        // crearActividad() deberá registrar PENDIENTE_ASIGNACION.
        return null;
    }

    private boolean esLiderFuncional(String cargo) {

        return "lider funcional".equalsIgnoreCase(cargo)
                || "líder funcional".equalsIgnoreCase(cargo);
    }

    private boolean esIngenieroVariable(String cargo) {

        String normalizado = cargo
                .trim()
                .toLowerCase(Locale.ROOT);

        return List.of(
                "ing. soluciones",
                "ing. requerimientos",
                "ing. funcional",
                "ingeniero de soluciones",
                "ingeniero de requerimientos",
                "ingeniero funcional"
        ).contains(normalizado);
    }

    private ResponseStatusException conflicto(String mensaje) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                mensaje
        );
    }
}
