
package co.com.bancoomeva.backlog.service;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.model.DemandaActividad;
import co.com.bancoomeva.backlog.model.DemandaAsignacionIniciativa;
import co.com.bancoomeva.backlog.model.DemandaFlujo;
import co.com.bancoomeva.backlog.model.Iniciativa;

import co.com.bancoomeva.backlog.repository.DemandaActividadConfigRepository;
import co.com.bancoomeva.backlog.repository.DemandaActividadRepository;
import co.com.bancoomeva.backlog.repository.DemandaAsignacionIniciativaRepository;
import co.com.bancoomeva.backlog.repository.DemandaFlujoRepository;
import co.com.bancoomeva.backlog.repository.DemandaLiderEquipoRepository;
import co.com.bancoomeva.backlog.repository.DemandaResponsableFuncionalRepository;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;

@Service
@Transactional
public class DemandaAsignacionIniciativaService {

    private static final String PENDIENTE = "PENDIENTE";
    private static final String PENDIENTE_ASIGNACION =
            "PENDIENTE_ASIGNACION";

    private final DemandaAsignacionIniciativaRepository repository;
    private final DemandaResponsableFuncionalRepository responsablesRepository;
    private final DemandaLiderEquipoRepository liderRepository;
    private final IniciativaRepository iniciativaRepository;
    private final DemandaActividadRepository actividadRepository;
    private final DemandaActividadConfigRepository configRepository;
    private final DemandaFlujoRepository flujoRepository;

    public DemandaAsignacionIniciativaService(
            DemandaAsignacionIniciativaRepository repository,
            DemandaResponsableFuncionalRepository responsablesRepository,
            DemandaLiderEquipoRepository liderRepository,
            IniciativaRepository iniciativaRepository,
            DemandaActividadRepository actividadRepository,
            DemandaActividadConfigRepository configRepository,
            DemandaFlujoRepository flujoRepository) {

        this.repository = repository;
        this.responsablesRepository = responsablesRepository;
        this.liderRepository = liderRepository;
        this.iniciativaRepository = iniciativaRepository;
        this.actividadRepository = actividadRepository;
        this.configRepository = configRepository;
        this.flujoRepository = flujoRepository;
    }

    // =====================================================
    // LISTAR HISTORIAL
    // =====================================================

    @Transactional(readOnly = true)
    public List<DemandaAsignacionIniciativa> listar(
            Long solicitudId) {

        validarSolicitud(solicitudId);
        obtenerIniciativa(solicitudId);

        return repository
                .findBySolicitudIdOrderByFechaAsignacionDesc(
                        solicitudId);
    }

    // =====================================================
    // CONSULTAR RESPONSABLE ACTIVO
    // =====================================================

    @Transactional(readOnly = true)
    public String obtenerResponsable(
            Long solicitudId,
            String cargo) {

        validarSolicitud(solicitudId);
        obtenerIniciativa(solicitudId);

        if (vacio(cargo)) {
            throw badRequest(
                    "El cargo funcional es obligatorio");
        }

        List<DemandaAsignacionIniciativa> asignaciones =
                repository.buscarAsignacionesActivasEquivalentes(
                        solicitudId,
                        cargo.trim());

        if (asignaciones.size() > 1) {
            throw conflicto(
                    "Existen múltiples asignaciones activas "
                    + "para el cargo " + cargo
                    + " en la iniciativa " + solicitudId
                    + ". Se requiere regularizar los datos.");
        }

        if (asignaciones.isEmpty()) {
            throw conflicto(
                    "No existe responsable asignado para el cargo "
                    + cargo
                    + " en la iniciativa " + solicitudId);
        }

        String username = asignaciones.get(0).getUsername();

        if (vacio(username)) {
            throw conflicto(
                    "La asignación activa no tiene usuario corporativo");
        }

        return username.trim();
    }

    // =====================================================
    // ASIGNAR O REASIGNAR RESPONSABLE
    // =====================================================

    public DemandaAsignacionIniciativa asignar(
            Long solicitudId,
            String equipo,
            String cargo,
            String username) {

        validarSolicitud(solicitudId);

        if (vacio(cargo) || vacio(username)) {
            throw badRequest(
                    "El cargo y el usuario son obligatorios");
        }

        final String cargoSolicitado = cargo.trim();
        final String usuarioSolicitado = username.trim();

        // 1. Bloquear iniciativa.

        Iniciativa iniciativa = iniciativaRepository
                .bloquearPorId(solicitudId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No existe la iniciativa "
                                        + solicitudId));

        String frente = iniciativa.getFrente();

        if (vacio(frente)) {
            throw conflicto(
                    "La iniciativa no tiene frente configurado");
        }

        final String frenteReal = frente.trim();

        if (!vacio(equipo)
                && !equipo.trim()
                        .equalsIgnoreCase(frenteReal)) {

            throw badRequest(
                    "El frente enviado no corresponde "
                    + "al frente de la iniciativa");
        }

        // 2. Validar usuario autorizado.

        validarUsuarioHabilitado(
                frenteReal,
                cargoSolicitado,
                usuarioSolicitado);

        // 3. Bloquear flujo manteniendo el orden actual.

        DemandaFlujo flujo = flujoRepository
                .bloquearPorIniciativaId(solicitudId)
                .orElse(null);

        // 4. Bloquear todas las asignaciones equivalentes.

        List<DemandaAsignacionIniciativa> anteriores =
                repository.bloquearAsignacionesActivasEquivalentes(
                        solicitudId,
                        cargoSolicitado);

        // No seleccionar arbitrariamente si hay duplicados.

        if (anteriores.size() > 1) {
            throw conflicto(
                    "La iniciativa " + solicitudId
                    + " tiene múltiples asignaciones activas "
                    + "para el cargo " + cargoSolicitado
                    + ". Regularice los registros antes "
                    + "de realizar una reasignación.");
        }

        if (anteriores.size() == 1) {

            DemandaAsignacionIniciativa actual =
                    anteriores.get(0);

            // Si es el mismo usuario, conservar el registro.

            if (!vacio(actual.getUsername())
                    && usuarioSolicitado.equalsIgnoreCase(
                            actual.getUsername().trim())) {

                if (flujo != null) {
                    reasignarActividadesPendientes(
                            flujo,
                            cargoSolicitado,
                            usuarioSolicitado);
                }

                return actual;
            }

            // Desactivar anterior conservando historial.

            actual.setActivo(false);
            repository.saveAndFlush(actual);
        }

        // 5. Crear asignación nueva.

        DemandaAsignacionIniciativa nueva =
                new DemandaAsignacionIniciativa();

        nueva.setSolicitudId(solicitudId);

        // Mantener una denominación consistente
        // para nuevas asignaciones de soluciones.

        nueva.setCargoFuncional(
                esIngenieroSoluciones(cargoSolicitado)
                        ? "Ing. Soluciones"
                        : cargoSolicitado
        );

        nueva.setUsername(usuarioSolicitado);
        nueva.setActivo(true);

        DemandaAsignacionIniciativa guardada =
                repository.saveAndFlush(nueva);

        // 6. Actualizar actividades pendientes.

        if (flujo != null) {
            reasignarActividadesPendientes(
                    flujo,
                    cargoSolicitado,
                    usuarioSolicitado);
        }

        return guardada;
    }

    // =====================================================
    // VALIDAR USUARIO HABILITADO
    // =====================================================

    private void validarUsuarioHabilitado(
            String frente,
            String cargo,
            String username) {

        if (esIngenieroSoluciones(cargo)) {

            boolean habilitado = responsablesRepository
                    .esIngenieroHabilitadoEnFrente(
                            username,
                            frente);

            if (!habilitado) {
                throw conflicto(
                        "El Ingeniero de Soluciones "
                        + username
                        + " no está habilitado para el frente "
                        + frente);
            }

            long otrosFrentes = responsablesRepository
                    .contarAsignacionesEnOtrosFrentes(
                            username,
                            frente);

            if (otrosFrentes > 0) {
                throw conflicto(
                        "El Ingeniero de Soluciones "
                        + username
                        + " tiene asignaciones activas "
                        + "en otros frentes. "
                        + "Debe pertenecer exclusivamente "
                        + "al frente " + frente);
            }

            return;
        }

        boolean habilitado = responsablesRepository
                .buscarAsignacionActiva(
                        frente,
                        cargo,
                        username)
                .isPresent();

        if (!habilitado && esCargoLiderFuncional(cargo)) {
            habilitado = liderRepository.esLiderActivo(
                    frente,
                    username);
        }

        if (!habilitado) {
            throw conflicto(
                    "El usuario " + username
                    + " no está habilitado para el cargo "
                    + cargo
                    + " en el frente " + frente);
        }
    }

    // =====================================================
    // SINCRONIZAR ACTIVIDADES PENDIENTES
    // =====================================================

    private void reasignarActividadesPendientes(
            DemandaFlujo flujo,
            String cargo,
            String nuevoResponsable) {

        List<DemandaActividad> actividades =
                actividadRepository
                        .findByFlujoIdOrderByFechaCreacionAsc(
                                flujo.getId());

        for (DemandaActividad actividad : actividades) {

            if (!esActividadAsignable(actividad)) {
                continue;
            }

            var configuracion = configRepository
                    .findByCodigoAndActivoTrue(
                            actividad.getCodigo());

            if (configuracion.isEmpty()) {
                continue;
            }

            String cargoActividad = configuracion
                    .get()
                    .getResponsableFuncional();

            if (!mismoCargo(cargoActividad, cargo)) {
                continue;
            }

            actividad.setResponsable(nuevoResponsable);

            if (PENDIENTE_ASIGNACION.equals(
                    actividad.getEstado())) {

                actividad.setEstado(PENDIENTE);
            }

            actividadRepository.save(actividad);
        }

        actividadRepository.flush();
    }

    // =====================================================
    // VALIDACIONES DE ACTIVIDADES
    // =====================================================

    private boolean esActividadAsignable(
            DemandaActividad actividad) {

        if (actividad == null) {
            return false;
        }

        String estado = actividad.getEstado();

        return PENDIENTE.equals(estado)
                || PENDIENTE_ASIGNACION.equals(estado);
    }

    private boolean esIngenieroSoluciones(String cargo) {

        String normalizado = normalizarCargo(cargo);

        return "ing. soluciones".equals(normalizado)
                || "ingeniero de soluciones".equals(normalizado);
    }

    private boolean esCargoLiderFuncional(String cargo) {

        return "lider funcional".equals(
                normalizarCargo(cargo));
    }

    private boolean mismoCargo(
            String cargoActividad,
            String cargoSolicitado) {

        String primero = normalizarCargo(cargoActividad);
        String segundo = normalizarCargo(cargoSolicitado);

        if (esIngenieroSoluciones(primero)
                && esIngenieroSoluciones(segundo)) {
            return true;
        }

        return primero.equals(segundo);
    }

    private String normalizarCargo(String cargo) {

        if (cargo == null) {
            return "";
        }

        return cargo.trim()
                .toLowerCase(Locale.ROOT)
                .replace('í', 'i');
    }

    // =====================================================
    // VALIDACIONES GENERALES
    // =====================================================

    private void validarSolicitud(Long solicitudId) {

        if (solicitudId == null || solicitudId <= 0) {
            throw badRequest(
                    "El identificador de iniciativa es inválido");
        }
    }

    private Iniciativa obtenerIniciativa(Long solicitudId) {

        return iniciativaRepository
                .findById(solicitudId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No existe la iniciativa "
                                        + solicitudId));
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private ResponseStatusException badRequest(
            String mensaje) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                mensaje);
    }

    private ResponseStatusException conflicto(
            String mensaje) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                mensaje);
    }
}
