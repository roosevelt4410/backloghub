
package co.com.bancoomeva.backlog.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.dto.demanda.RegistroAvanceDemandaRequest;
import co.com.bancoomeva.backlog.dto.demanda.SolicitudDemandaResponse;
import co.com.bancoomeva.backlog.model.DemandaActividad;
import co.com.bancoomeva.backlog.model.DemandaActividadConfig;
import co.com.bancoomeva.backlog.model.DemandaFlujo;
import co.com.bancoomeva.backlog.model.DemandaResponsableFuncional;
import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.repository.DemandaActividadConfigRepository;
import co.com.bancoomeva.backlog.repository.DemandaActividadDependenciaRepository;
import co.com.bancoomeva.backlog.repository.DemandaActividadRepository;
import co.com.bancoomeva.backlog.repository.DemandaAsignacionIniciativaRepository;
import co.com.bancoomeva.backlog.repository.DemandaFlujoRepository;
import co.com.bancoomeva.backlog.repository.DemandaLiderEquipoRepository;
import co.com.bancoomeva.backlog.repository.DemandaResponsableFuncionalRepository;

@Service
public class MotorDemandaService {

    private static final String PENDIENTE = "PENDIENTE";
    private static final String COMPLETADA = "COMPLETADA";
    private static final String DEVUELTA = "DEVUELTA";
    private static final String REGISTRO_AVANCE = "REGISTRO_AVANCE";
    private static final String APROBACION = "APROBACION";

    private static final String EN_GESTION = "EN_GESTION";
    private static final String PENDIENTE_CONFIGURACION =
            "PENDIENTE_CONFIGURACION";
    private static final String FINALIZADA = "FINALIZADA";

    private static final String ULTIMA_ACTIVIDAD = "7.2";

    private static final Set<String> CARGOS_MULTIPLES = Set.of(
            "ing. soluciones",
            "ing. requerimientos",
            "ing. funcional",
            "ingeniero de soluciones",
            "ingeniero de requerimientos",
            "ingeniero funcional"
    );

    private static final Map<String, String> RUTAS_DEVOLUCION =
            Map.of(
                    "3.4", "3.3",
                    "3.5", "3.2",
                    "3.6", "3.1",
                    "3.11", "3.10",
                    "4.8", "4.6",
                    "5.8", "5.4"
            );

    private final DemandaFlujoRepository flujoRepository;
    private final DemandaActividadRepository actividadRepository;
    private final DemandaActividadConfigRepository configRepository;
    private final DemandaActividadDependenciaRepository dependenciaRepository;
    private final DemandaResponsableFuncionalRepository responsableRepository;
    private final DemandaLiderEquipoRepository liderRepository;
    private final DemandaAsignacionIniciativaRepository asignacionRepository;
    private final SolicitudDemandaService solicitudService;
    private final DemandaResponsableResolverService responsableResolver;

    public MotorDemandaService(
            DemandaFlujoRepository flujoRepository,
            DemandaActividadRepository actividadRepository,
            DemandaActividadConfigRepository configRepository,
            DemandaActividadDependenciaRepository dependenciaRepository,
            DemandaResponsableFuncionalRepository responsableRepository,
            DemandaLiderEquipoRepository liderRepository,
            SolicitudDemandaService solicitudService,
            DemandaAsignacionIniciativaRepository asignacionRepository,
            DemandaResponsableResolverService responsableResolver) {

        this.flujoRepository = flujoRepository;
        this.actividadRepository = actividadRepository;
        this.configRepository = configRepository;
        this.dependenciaRepository = dependenciaRepository;
        this.responsableRepository = responsableRepository;
        this.liderRepository = liderRepository;
        this.solicitudService = solicitudService;
        this.asignacionRepository = asignacionRepository;
        this.responsableResolver = responsableResolver;
    }

    // =====================================================
    // COMPLETAR ACTIVIDAD
    // =====================================================

    @Transactional
    public SolicitudDemandaResponse completar(
            Long iniciativaId,
            String codigo,
            RegistroAvanceDemandaRequest request,
            String username) {

        validarEntrada(iniciativaId, codigo, request, username);

        String codigoActual = codigo.trim();
        String usuarioActual = username.trim();

        if ("1.1".equals(codigoActual)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La correccion 1.1 debe realizarse mediante "
                            + "/api/demanda/solicitudes/{id}/corregir-reenviar"
            );
        }

        DemandaFlujo flujo = flujoRepository
                .bloquearPorIniciativaId(iniciativaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe flujo para la iniciativa"
                ));

        Iniciativa iniciativa = flujo.getIniciativa();

        if (iniciativa == null) {
            throw conflicto(
                    "El flujo no tiene iniciativa asociada"
            );
        }

        DemandaActividadConfig config =
                obtenerConfig(codigoActual);

        if (!REGISTRO_AVANCE.equals(config.getTipoRegistro())) {
            throw conflicto(
                    "La actividad requiere otra operacion: "
                            + config.getTipoRegistro()
            );
        }

        DemandaActividad actividad = obtenerPendiente(
                flujo.getId(),
                codigoActual
        );

        validarResponsable(actividad, usuarioActual);
        validarFasePendiente(flujo, config);
        validarPredecesoras(flujo.getId(), codigoActual);

        actividad.setEstado(COMPLETADA);
        actividad.setResponsable(usuarioActual);
        actividad.setObservaciones(
                request.observaciones().trim()
        );
        actividad.setHorasEjecutadas(
                request.horasEjecutadas()
        );
        actividad.setFechaFinalizacion(LocalDateTime.now());

        actividadRepository.saveAndFlush(actividad);

        activarSucesoras(
                flujo,
                iniciativa,
                config
        );

        reactivarAprobacionesDevueltas(
                flujo,
                iniciativa,
                codigoActual
        );

        actualizarReferenciaYEstado(
                flujo,
                iniciativa,
                codigoActual
        );

        flujoRepository.saveAndFlush(flujo);

        return solicitudService.consultar(iniciativaId);
    }

    // =====================================================
    // ACTIVAR SUCESORAS
    // =====================================================



private void activarSucesoras(
        DemandaFlujo flujo,
        Iniciativa iniciativa,
        DemandaActividadConfig actual) {

    List<String> sucesoras = dependenciaRepository
            .buscarCodigosSucesores(actual.getCodigo());

    for (String codigoSucesor : sucesoras) {

        // 1. Esperar a que todas las predecesoras
        // estén completadas.
        if (!predecesorasCompletadas(
                flujo.getId(),
                codigoSucesor)) {
            continue;
        }

        // 2. Validar configuración activa.
        DemandaActividadConfig siguiente =
                configRepository
                        .findByCodigoAndActivoTrue(codigoSucesor)
                        .orElseThrow(() -> conflicto(
                                "No es posible continuar desde "
                                        + actual.getCodigo()
                                        + ": la actividad "
                                        + codigoSucesor
                                        + " está inactiva o no configurada"
                        ));

        // 3. Validar transición de fase.
        validarTransicionFase(actual, siguiente);

        // 4. Evitar duplicados y reejecuciones
        // fuera del proceso de devolución.
        if (!puedeCrearNuevaEjecucion(
                flujo.getId(),
                codigoSucesor)) {
            continue;
        }

        // 5. Resolver responsable.
        String responsable = resolverResponsable(
                iniciativa,
                siguiente
        );

        // 6. Crear actividad pendiente.
        crearActividad(
                flujo,
                siguiente,
                responsable
        );
    }
}



    // =====================================================
    // REACTIVAR APROBACIONES DEVUELTAS
    // =====================================================

    private void reactivarAprobacionesDevueltas(
            DemandaFlujo flujo,
            Iniciativa iniciativa,
            String codigoCorreccionCompletada) {

        for (Map.Entry<String, String> ruta :
                RUTAS_DEVOLUCION.entrySet()) {

            String codigoAprobacion = ruta.getKey();
            String codigoCorreccion = ruta.getValue();

            if (!codigoCorreccion.equals(
                    codigoCorreccionCompletada)) {
                continue;
            }

            List<DemandaActividad> historial =
                    actividadRepository
                            .findByFlujoIdOrderByFechaCreacionAsc(
                                    flujo.getId()
                            );

            Optional<DemandaActividad> ultimaAprobacion =
                    buscarUltimaEjecucion(
                            historial,
                            codigoAprobacion
                    );

            if (ultimaAprobacion.isEmpty()) {
                continue;
            }

            // Solo una aprobacion DEVUELTA puede
            // generar una nueva ejecucion.
            if (!DEVUELTA.equals(
                    ultimaAprobacion.get().getEstado())) {
                continue;
            }

            DemandaActividadConfig config =
                    configRepository
                            .findByCodigoAndActivoTrue(codigoAprobacion)
                            .orElseThrow(() -> conflicto(
                                    "La aprobacion "
                                            + codigoAprobacion
                                            + " esta inactiva o no configurada"
                            ));

            if (!APROBACION.equals(config.getTipoRegistro())) {
                throw conflicto(
                        "La actividad " + codigoAprobacion
                                + " debe estar configurada como APROBACION"
                );
            }

            if (!predecesorasCompletadas(
                    flujo.getId(),
                    codigoAprobacion)) {
                continue;
            }

            // Comprobar nuevamente la ultima ejecucion.
            // Evita crear una nueva si ya existe otra.
            List<DemandaActividad> historialActualizado =
                    actividadRepository
                            .findByFlujoIdOrderByFechaCreacionAsc(
                                    flujo.getId()
                            );

            Optional<DemandaActividad> ultimaActual =
                    buscarUltimaEjecucion(
                            historialActualizado,
                            codigoAprobacion
                    );

            if (ultimaActual.isEmpty()
                    || !DEVUELTA.equals(
                            ultimaActual.get().getEstado())) {
                continue;
            }

            String responsable = resolverResponsable(
                    iniciativa,
                    config
            );

            crearActividad(
                    flujo,
                    config,
                    responsable
            );
        }
    }

    // =====================================================
    // VALIDACIONES DE ENTRADA
    // =====================================================

    private void validarEntrada(
            Long iniciativaId,
            String codigo,
            RegistroAvanceDemandaRequest request,
            String username) {

        if (iniciativaId == null || iniciativaId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identificador de iniciativa invalido"
            );
        }

        if (codigo == null || codigo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar el codigo de actividad"
            );
        }

        if (username == null || username.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario autenticado no identificado"
            );
        }

        if (request == null
                || request.observaciones() == null
                || request.observaciones().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las observaciones son obligatorias"
            );
        }

        if (request.horasEjecutadas() != null
                && request.horasEjecutadas().signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Las horas ejecutadas no pueden ser negativas"
            );
        }
    }

    // =====================================================
    // CONFIGURACION
    // =====================================================

    private DemandaActividadConfig obtenerConfig(String codigo) {

        return configRepository
                .findByCodigoAndActivoTrue(codigo)
                .orElseThrow(() -> conflicto(
                        "Actividad no configurada o inactiva: " + codigo
                ));
    }

    private void validarFasePendiente(
            DemandaFlujo flujo,
            DemandaActividadConfig config) {

        if (config.getFase() == null) {
            throw conflicto(
                    "La actividad no tiene fase configurada"
            );
        }

        if (flujo.getFaseActual() == null
                || config.getFase() < flujo.getFaseActual()) {
            throw conflicto(
                    "La actividad pertenece a una fase anterior "
                            + "a la fase activa del flujo"
            );
        }
    }

    // =====================================================
    // ACTIVIDADES PENDIENTES
    // =====================================================

    private DemandaActividad obtenerPendiente(
            Long flujoId,
            String codigo) {

        List<DemandaActividad> pendientes =
                actividadRepository.findByFlujoIdAndEstado(
                        flujoId,
                        PENDIENTE
                ).stream()
                .filter(a -> codigo.equals(a.getCodigo()))
                .toList();

        if (pendientes.size() != 1) {
            throw conflicto(
                    "Debe existir una unica actividad pendiente: "
                            + codigo
            );
        }

        return pendientes.get(0);
    }

    private void validarResponsable(
            DemandaActividad actividad,
            String username) {

        if (actividad.getResponsable() == null
                || !actividad.getResponsable()
                        .trim()
                        .equalsIgnoreCase(username)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No eres el responsable asignado a la actividad "
                            + actividad.getCodigo()
            );
        }
    }

    // =====================================================
    // DEPENDENCIAS
    // =====================================================

    private void validarPredecesoras(
            Long flujoId,
            String codigoActividad) {

        if (!predecesorasCompletadas(
                flujoId,
                codigoActividad)) {

            throw conflicto(
                    "No se han completado las predecesoras vigentes "
                            + "de la actividad " + codigoActividad
            );
        }
    }

    private boolean predecesorasCompletadas(
            Long flujoId,
            String codigoActividad) {

        List<String> predecesoras = dependenciaRepository
                .buscarCodigosPredecesores(codigoActividad);

        if (predecesoras.isEmpty()) {
            return true;
        }

        List<DemandaActividad> historial = actividadRepository
                .findByFlujoIdOrderByFechaCreacionAsc(flujoId);

        for (String codigoPredecesor : predecesoras) {

            Optional<DemandaActividad> ultima =
                    buscarUltimaEjecucion(
                            historial,
                            codigoPredecesor
                    );

            if (ultima.isEmpty()
                    || !COMPLETADA.equals(
                            ultima.get().getEstado())) {
                return false;
            }
        }

        return true;
    }

    private Optional<DemandaActividad> buscarUltimaEjecucion(
            List<DemandaActividad> historial,
            String codigo) {

        return historial.stream()
                .filter(a -> codigo.equals(a.getCodigo()))
                .max(
                        Comparator.comparing(
                                DemandaActividad::getId
                        )
                );
    }

    // =====================================================
    // CONTROL DE REEJECUCIONES
    // =====================================================

    private boolean puedeCrearNuevaEjecucion(
            Long flujoId,
            String codigo) {

        List<DemandaActividad> historial = actividadRepository
                .findByFlujoIdOrderByFechaCreacionAsc(flujoId);

        // Una actividad normal se crea una sola vez.
        // Las reactivaciones tienen un flujo separado.
        return buscarUltimaEjecucion(
                historial,
                codigo
        ).isEmpty();
    }

    // =====================================================
    // CREAR ACTIVIDAD
    // =====================================================


private void crearActividad(
        DemandaFlujo flujo,
        DemandaActividadConfig config,
        String responsable) {

    if (flujo == null || config == null) {
        throw conflicto(
                "No es posible crear una actividad sin flujo o configuración"
        );
    }

    boolean asignada = responsable != null
            && !responsable.isBlank();

    DemandaActividad nueva = new DemandaActividad();

    nueva.setFlujo(flujo);
    nueva.setCodigo(config.getCodigo());
    nueva.setNombre(config.getNombre());

    nueva.setResponsable(
            asignada ? responsable.trim() : null
    );

    nueva.setEstado(
            asignada ? PENDIENTE : "PENDIENTE_ASIGNACION"
    );

    actividadRepository.saveAndFlush(nueva);
}


    // =====================================================
    // ACTUALIZAR ESTADO DEL FLUJO
    // =====================================================



private void actualizarReferenciaYEstado(
        DemandaFlujo flujo,
        Iniciativa iniciativa,
        String codigoCompletado) {

    // Consultar actividades pendientes.
    List<DemandaActividad> pendientes = new ArrayList<>(
            actividadRepository.findByFlujoIdAndEstado(
                    flujo.getId(),
                    PENDIENTE
            )
    );

    // Incluir actividades pendientes de asignación.
    pendientes.addAll(
            actividadRepository.findByFlujoIdAndEstado(
                    flujo.getId(),
                    "PENDIENTE_ASIGNACION"
            )
    );

    // Si existen actividades pendientes, el flujo continúa.
    if (!pendientes.isEmpty()) {

        DemandaActividad referencia = pendientes.stream()
                .min(
                        Comparator
                                .comparingInt(
                                        (DemandaActividad a) ->
                                                obtenerFase(a.getCodigo())
                                )
                                .thenComparing(
                                        DemandaActividad::getCodigo
                                )
                )
                .orElseThrow();

        flujo.setActividadActual(referencia.getCodigo());

        flujo.setFaseActual(
                obtenerFase(referencia.getCodigo())
        );

        flujo.setEstado(EN_GESTION);
        iniciativa.setEstado(EN_GESTION);

        return;
    }

    // Sin pendientes: conservar la última actividad completada.
    flujo.setActividadActual(codigoCompletado);

    flujo.setFaseActual(
            obtenerFase(codigoCompletado)
    );

    // Finalizar únicamente si se completó la última actividad
    // y no existen otras actividades pendientes.
    if (ULTIMA_ACTIVIDAD.equals(codigoCompletado)) {

        flujo.setEstado(FINALIZADA);
        iniciativa.setEstado(FINALIZADA);

        return;
    }

    // No existen actividades pendientes, pero el proceso
    // todavía no ha llegado a su actividad final.
    flujo.setEstado(PENDIENTE_CONFIGURACION);
    iniciativa.setEstado(PENDIENTE_CONFIGURACION);
}



    // =====================================================
    // TRANSICIONES DE FASE
    // =====================================================

    private void validarTransicionFase(
            DemandaActividadConfig actual,
            DemandaActividadConfig siguiente) {

        if (actual.getFase() == null
                || siguiente.getFase() == null) {
            throw conflicto(
                    "La fase no esta configurada"
            );
        }

        if (siguiente.getFase() < actual.getFase()
                || siguiente.getFase() > actual.getFase() + 1) {

            throw conflicto(
                    "Transicion de fase no permitida: "
                            + actual.getCodigo()
                            + " -> "
                            + siguiente.getCodigo()
            );
        }
    }

    // =====================================================
    // RESOLVER RESPONSABLE
    // =====================================================


private String resolverResponsable(
            Iniciativa iniciativa,
            DemandaActividadConfig config) {

        return responsableResolver.resolver(iniciativa, config);
    }

private boolean esLiderFuncional(String cargo) {
    return "lider funcional".equalsIgnoreCase(cargo)
            || "líder funcional".equalsIgnoreCase(cargo);
}


    // =====================================================
    // OBTENER FASE
    // =====================================================

    private int obtenerFase(String codigo) {

        DemandaActividadConfig config = obtenerConfig(codigo);

        if (config.getFase() == null) {
            throw conflicto(
                    "La actividad " + codigo
                            + " no tiene fase configurada"
            );
        }

        return config.getFase();
    }

    private ResponseStatusException conflicto(String mensaje) {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                mensaje
        );
    }
}
