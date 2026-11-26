
package co.com.bancoomeva.backlog.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.ArrayList;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.dto.demanda.DecisionDemandaRequest;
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
import co.com.bancoomeva.backlog.repository.IniciativaRepository;

@Service
public class EvaluacionDemandaService {

    private static final String PENDIENTE = "PENDIENTE";
    private static final String PENDIENTE_ASIGNACION = "PENDIENTE_ASIGNACION";
    private static final String COMPLETADA = "COMPLETADA";
    private static final String DEVUELTA = "DEVUELTA";
    private static final String APROBACION = "APROBACION";

    private static final Set<String> APROBACIONES_GENERICAS = Set.of(
            "3.4", "3.5", "3.6", "3.11", "4.8", "5.8"
    );

    private static final Set<String> CARGOS_MULTIPLES = Set.of(
            "ing. soluciones",
            "ing. requerimientos",
            "ing. funcional",
            "ingeniero de soluciones",
            "ingeniero de requerimientos",
            "ingeniero funcional"
    );

    private final DemandaFlujoRepository flujoRepository;
    private final DemandaActividadRepository actividadRepository;
    private final DemandaLiderEquipoRepository liderRepository;
    private final IniciativaRepository iniciativaRepository;
    private final DemandaActividadConfigRepository configRepository;
    private final DemandaActividadDependenciaRepository dependenciaRepository;
    private final DemandaResponsableFuncionalRepository responsableRepository;
    private final DemandaAsignacionIniciativaRepository asignacionRepository;
    private final DemandaResponsableResolverService responsableResolver;

    public EvaluacionDemandaService(
            DemandaFlujoRepository flujoRepository,
            DemandaActividadRepository actividadRepository,
            DemandaLiderEquipoRepository liderRepository,
            IniciativaRepository iniciativaRepository,
            DemandaActividadConfigRepository configRepository,
            DemandaActividadDependenciaRepository dependenciaRepository,
            DemandaResponsableFuncionalRepository responsableRepository,
            DemandaAsignacionIniciativaRepository asignacionRepository,
            DemandaResponsableResolverService responsableResolver) {

        this.flujoRepository = flujoRepository;
        this.actividadRepository = actividadRepository;
        this.liderRepository = liderRepository;
        this.iniciativaRepository = iniciativaRepository;
        this.configRepository = configRepository;
        this.dependenciaRepository = dependenciaRepository;
        this.responsableRepository = responsableRepository;
        this.asignacionRepository = asignacionRepository;
        this.responsableResolver = responsableResolver;
    }

    // =====================================================
    // FASE 1 - APROBAR 1.2
    // =====================================================

    @Transactional
    public SolicitudDemandaResponse aprobar(
            Long iniciativaId,
            DecisionDemandaRequest request,
            String username) {

        DemandaFlujo flujo = obtenerFlujoBloqueado(iniciativaId);
        Iniciativa iniciativa = flujo.getIniciativa();

        validarEstadoEvaluacion(flujo);

        DemandaActividad evaluacion =
                obtenerActividadPendiente(flujo, "1.2");

        validarResponsable(evaluacion, username);

        DemandaActividadConfig siguiente = obtenerConfig("1.3");

        validarDependenciaConfigurada("1.3", "1.2");

        String responsable = resolverResponsable(
                iniciativa, siguiente
        );

        validarSinPendiente(flujo, "1.3");

        completarAprobacion(evaluacion, request, username);

        crearActividad(flujo, siguiente, responsable);

        actualizarFlujo(
                flujo,
                iniciativa,
                1,
                "1.3",
                "PENDIENTE_PLANEACION"
        );

        return construirRespuesta(iniciativa, flujo);
    }

    // =====================================================
    // FASE 1 - DEVOLVER 1.2 A 1.1
    // =====================================================

    @Transactional
    public SolicitudDemandaResponse devolver(
            Long iniciativaId,
            DecisionDemandaRequest request,
            String username) {

        validarMotivo(request);

        DemandaFlujo flujo = obtenerFlujoBloqueado(iniciativaId);
        Iniciativa iniciativa = flujo.getIniciativa();

        validarEstadoEvaluacion(flujo);

        DemandaActividad evaluacion =
                obtenerActividadPendiente(flujo, "1.2");

        validarResponsable(evaluacion, username);

        String solicitante = iniciativa.getUsuarioSolicitante();

        if (solicitante == null || solicitante.isBlank()) {
            throw conflicto(
                    "La iniciativa no tiene usuario solicitante"
            );
        }

        validarSinPendiente(flujo, "1.1");

        registrarDevolucion(evaluacion, request, username);

        crearActividad(
                flujo,
                obtenerConfig("1.1"),
                solicitante.trim()
        );

        actualizarFlujo(
                flujo,
                iniciativa,
                1,
                "1.1",
                "DEVUELTA_A_SOLICITANTE"
        );

        return construirRespuesta(iniciativa, flujo);
    }

    // =====================================================
    // FASE 2 - APROBAR 2.5
    // =====================================================

    @Transactional
    public SolicitudDemandaResponse aprobarHistoriaFuncional(
            Long iniciativaId,
            DecisionDemandaRequest request,
            String username) {

        DemandaFlujo flujo = obtenerFlujoBloqueado(iniciativaId);
        Iniciativa iniciativa = flujo.getIniciativa();

        validarFase(flujo, 2);

        DemandaActividad aprobacion =
                obtenerActividadPendiente(flujo, "2.5");

        validarResponsable(aprobacion, username);
        validarTipoAprobacion("2.5");
        validarPredecesorasVigentes(flujo, "2.5");

        DemandaActividadConfig siguiente = obtenerConfig("2.6");

        validarDependenciaConfigurada("2.6", "2.5");

        String responsable = resolverResponsable(
                iniciativa, siguiente
        );

        validarSinPendiente(flujo, "2.6");

        completarAprobacion(aprobacion, request, username);

        crearActividad(flujo, siguiente, responsable);

        actualizarFlujo(
                flujo,
                iniciativa,
                2,
                "2.6",
                "EN_GESTION"
        );

        return construirRespuesta(iniciativa, flujo);
    }

    // =====================================================
    // FASE 2 - DEVOLVER 2.5 A 2.3
    // =====================================================

    @Transactional
    public SolicitudDemandaResponse devolverHistoriaFuncional(
            Long iniciativaId,
            DecisionDemandaRequest request,
            String username) {

        validarMotivo(request);

        DemandaFlujo flujo = obtenerFlujoBloqueado(iniciativaId);
        Iniciativa iniciativa = flujo.getIniciativa();

        validarFase(flujo, 2);

        DemandaActividad aprobacion =
                obtenerActividadPendiente(flujo, "2.5");

        validarResponsable(aprobacion, username);
        validarTipoAprobacion("2.5");
        validarPredecesorasVigentes(flujo, "2.5");

        DemandaActividadConfig refinamiento = obtenerConfig("2.3");

        String responsable = resolverResponsable(
                iniciativa, refinamiento
        );

        validarSinPendiente(flujo, "2.3");

        registrarDevolucion(aprobacion, request, username);

        crearActividad(flujo, refinamiento, responsable);

        actualizarFlujo(
                flujo,
                iniciativa,
                2,
                "2.3",
                "EN_GESTION"
        );

        return construirRespuesta(iniciativa, flujo);
    }

    // =====================================================
    // APROBACIONES GENERICAS - FASES 3, 4 Y 5
    // =====================================================

    @Transactional
    public SolicitudDemandaResponse aprobarActividad(
            Long iniciativaId,
            String codigo,
            DecisionDemandaRequest request,
            String username) {

        validarCodigoAprobacionGenerica(codigo);

        DemandaFlujo flujo = obtenerFlujoBloqueado(iniciativaId);
        Iniciativa iniciativa = flujo.getIniciativa();

        validarTipoAprobacion(codigo);

        DemandaActividad actividad =
                obtenerActividadPendiente(flujo, codigo);

        validarResponsable(actividad, username);
        validarPredecesorasVigentes(flujo, codigo);

        List<ActividadPorCrear> nuevas =
                prepararSucesoras(flujo, iniciativa, codigo);

        completarAprobacion(actividad, request, username);

        for (ActividadPorCrear nueva : nuevas) {
            crearActividad(
                    flujo,
                    nueva.config(),
                    nueva.responsable()
            );
        }

        actualizarReferenciaFlujo(flujo, iniciativa);

        return construirRespuesta(iniciativa, flujo);
    }

    // =====================================================
    // DEVOLUCIONES GENERICAS - FASES 3, 4 Y 5
    // =====================================================

    @Transactional
    public SolicitudDemandaResponse devolverActividad(
            Long iniciativaId,
            String codigo,
            DecisionDemandaRequest request,
            String username) {

        validarCodigoAprobacionGenerica(codigo);
        validarMotivo(request);

        DemandaFlujo flujo = obtenerFlujoBloqueado(iniciativaId);
        Iniciativa iniciativa = flujo.getIniciativa();

        validarTipoAprobacion(codigo);

        DemandaActividad aprobacion =
                obtenerActividadPendiente(flujo, codigo);

        validarResponsable(aprobacion, username);
        validarPredecesorasVigentes(flujo, codigo);

        String codigoRetorno = obtenerCodigoRetorno(codigo);

        DemandaActividadConfig retorno =
                obtenerConfig(codigoRetorno);

        String responsable = resolverResponsable(
                iniciativa, retorno
        );

        validarSinPendiente(flujo, codigoRetorno);

        registrarDevolucion(aprobacion, request, username);

        crearActividad(flujo, retorno, responsable);

        actualizarReferenciaFlujo(flujo, iniciativa);

        return construirRespuesta(iniciativa, flujo);
    }

    private void validarCodigoAprobacionGenerica(String codigo) {

        if (codigo == null
                || !APROBACIONES_GENERICAS.contains(codigo.trim())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La actividad no admite aprobacion generica: "
                            + codigo
            );
        }
    }

    // Rutas propuestas para QA.
    // Validar con el equipo funcional antes de produccion.
    private String obtenerCodigoRetorno(String codigo) {

        return switch (codigo) {
            case "3.4" -> "3.3";
            case "3.5" -> "3.2";
            case "3.6" -> "3.1";
            case "3.11" -> "3.10";
            case "4.8" -> "4.6";
            case "5.8" -> "5.4";
            default -> throw conflicto(
                    "No existe ruta de devolucion para " + codigo
            );
        };
    }

    private record ActividadPorCrear(
            DemandaActividadConfig config,
            String responsable
    ) {}

    private List<ActividadPorCrear> prepararSucesoras(
            DemandaFlujo flujo,
            Iniciativa iniciativa,
            String codigoActual) {

        List<String> codigos = dependenciaRepository
                .buscarCodigosSucesores(codigoActual);

        List<DemandaActividad> historial = actividadRepository
                .findByFlujoIdOrderByFechaCreacionAsc(
                        flujo.getId()
                );

        return codigos.stream()
                .distinct()
                .map(codigoSucesor -> {

                    Optional<DemandaActividadConfig> config =
                            configRepository
                                    .findByCodigoAndActivoTrue(
                                            codigoSucesor
                                    );

                    if (config.isEmpty()) {
                        throw conflicto(
                                "No es posible continuar desde "
                                        + codigoActual
                                        + ": la actividad sucesora "
                                        + codigoSucesor
                                        + " está inactiva o no configurada"
                        );
                    }

                    if (!predecesorasCompletadasTrasAprobar(
                            codigoSucesor,
                            codigoActual,
                            historial)) {
                        return null;
                    }

                    if (!puedeCrearNuevaEjecucion(
                            codigoSucesor, historial)) {
                        return null;
                    }

                    // Una aprobacion DEVUELTA solo puede reabrirse
                    // desde la correccion definida en el motor.
                    // No se reactiva por una sucesion normal.
                    if (buscarUltima(historial, codigoSucesor)
                            .map(a -> DEVUELTA.equals(a.getEstado()))
                            .orElse(false)) {
                        return null;
                    }

                    return new ActividadPorCrear(
                            config.get(),
                            resolverResponsable(
                                    iniciativa, config.get()
                            )
                    );
                })
                .filter(a -> a != null)
                .toList();
    }

    private boolean predecesorasCompletadasTrasAprobar(
            String codigoSucesor,
            String codigoActual,
            List<DemandaActividad> historial) {

        List<String> predecesoras = dependenciaRepository
                .buscarCodigosPredecesores(codigoSucesor);

        for (String predecesora : predecesoras) {

            if (predecesora.equals(codigoActual)) {
                continue;
            }

            Optional<DemandaActividad> ultima =
                    buscarUltima(historial, predecesora);

            if (ultima.isEmpty()
                    || !COMPLETADA.equals(
                            ultima.get().getEstado())) {
                return false;
            }
        }

        return true;
    }

    private boolean puedeCrearNuevaEjecucion(
            String codigo,
            List<DemandaActividad> historial) {

        // Las sucesoras normales solo se crean
        // cuando no existe una ejecución anterior.
        // Las devoluciones tienen un flujo separado.
        return buscarUltima(
                historial,
                codigo
        ).isEmpty();
    }

    private Optional<DemandaActividad> buscarUltima(
            List<DemandaActividad> historial,
            String codigo) {

        return historial.stream()
                .filter(a -> codigo.equals(a.getCodigo()))
                .max(Comparator.comparing(DemandaActividad::getId));
    }

    // =====================================================
    // VALIDACIONES
    // =====================================================

    private DemandaFlujo obtenerFlujoBloqueado(Long iniciativaId) {

        if (iniciativaId == null || iniciativaId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identificador de iniciativa invalido"
            );
        }

        return flujoRepository
                .bloquearPorIniciativaId(iniciativaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe un flujo de demanda para la iniciativa"
                ));
    }

    private void validarEstadoEvaluacion(DemandaFlujo flujo) {

        if (!Integer.valueOf(1).equals(flujo.getFaseActual())
                || !"1.2".equals(flujo.getActividadActual())
                || !"PENDIENTE_EVALUACION".equals(flujo.getEstado())) {

            throw conflicto(
                    "La solicitud no esta pendiente de evaluacion"
            );
        }
    }

    private void validarFase(DemandaFlujo flujo, int fase) {

        if (!Integer.valueOf(fase).equals(flujo.getFaseActual())) {
            throw conflicto(
                    "La iniciativa no esta en la fase " + fase
            );
        }
    }

    private DemandaActividad obtenerActividadPendiente(
            DemandaFlujo flujo,
            String codigo) {

        List<DemandaActividad> pendientes =
                actividadRepository.findByFlujoIdAndCodigoAndEstado(
                        flujo.getId(),
                        codigo,
                        PENDIENTE
                );

        if (pendientes.size() != 1) {
            throw conflicto(
                    "Debe existir una unica actividad "
                            + codigo + " pendiente"
            );
        }

        return pendientes.get(0);
    }

    private void validarResponsable(
            DemandaActividad actividad,
            String username) {

        if (username == null
                || actividad.getResponsable() == null
                || !actividad.getResponsable()
                        .trim()
                        .equalsIgnoreCase(username.trim())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No eres el responsable asignado a la actividad "
                            + actividad.getCodigo()
            );
        }
    }

    private DemandaActividadConfig obtenerConfig(String codigo) {

        return configRepository
                .findByCodigoAndActivoTrue(codigo)
                .orElseThrow(() -> conflicto(
                        "Actividad no configurada o inactiva: " + codigo
                ));
    }

    private void validarTipoAprobacion(String codigo) {

        if (!APROBACION.equals(
                obtenerConfig(codigo).getTipoRegistro())) {

            throw conflicto(
                    "La actividad " + codigo
                            + " no esta configurada como aprobacion"
            );
        }
    }

    private void validarDependenciaConfigurada(
            String actividad,
            String predecesora) {

        if (!dependenciaRepository
                .existsByActividadCodigoAndPredecesoraCodigo(
                        actividad, predecesora)) {

            throw conflicto(
                    "No existe dependencia configurada: "
                            + predecesora + " -> " + actividad
            );
        }
    }

    private void validarPredecesorasVigentes(
            DemandaFlujo flujo,
            String codigo) {

        List<String> predecesoras = dependenciaRepository
                .buscarCodigosPredecesores(codigo);

        if (predecesoras.isEmpty()) {
            throw conflicto(
                    "La actividad " + codigo
                            + " no tiene predecesoras configuradas"
            );
        }

        List<DemandaActividad> historial = actividadRepository
                .findByFlujoIdOrderByFechaCreacionAsc(
                        flujo.getId()
                );

        for (String predecesora : predecesoras) {

            DemandaActividad ultima = buscarUltima(
                    historial, predecesora
            ).orElseThrow(() -> conflicto(
                    "No existe ejecucion de la predecesora "
                            + predecesora
            ));

            if (!COMPLETADA.equals(ultima.getEstado())) {
                throw conflicto(
                        "La predecesora " + predecesora
                                + " no esta completada"
                );
            }
        }
    }

    private void validarSinPendiente(
            DemandaFlujo flujo,
            String codigo) {

        if (actividadRepository
                .existsByFlujoIdAndCodigoAndEstado(
                        flujo.getId(), codigo, PENDIENTE)
                || actividadRepository
                .existsByFlujoIdAndCodigoAndEstado(
                        flujo.getId(), codigo, PENDIENTE_ASIGNACION)) {

            throw conflicto(
                    "Ya existe una actividad pendiente: " + codigo
            );
        }
    }

    private void validarMotivo(DecisionDemandaRequest request) {

        if (request == null
                || request.observaciones() == null
                || request.observaciones().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar el motivo de la devolucion"
            );
        }
    }

    // =====================================================
    // RESPONSABLES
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

    private boolean esCargoVariable(String cargo) {
        String normalizado = cargo.toLowerCase(java.util.Locale.ROOT);
        return CARGOS_MULTIPLES.contains(normalizado);
    }

    // =====================================================
    // CAMBIOS DE ESTADO
    // =====================================================

    private void completarAprobacion(
            DemandaActividad actividad,
            DecisionDemandaRequest request,
            String username) {

        actividad.setEstado(COMPLETADA);
        actividad.setDecision("APROBADA");
        actividad.setResponsable(username.trim());

        actividad.setObservaciones(
                request == null || request.observaciones() == null
                        ? null
                        : request.observaciones().trim()
        );

        actividad.setFechaFinalizacion(LocalDateTime.now());

        actividadRepository.saveAndFlush(actividad);
    }

    private void registrarDevolucion(
            DemandaActividad actividad,
            DecisionDemandaRequest request,
            String username) {

        actividad.setEstado(DEVUELTA);
        actividad.setDecision(DEVUELTA);
        actividad.setResponsable(username.trim());
        actividad.setObservaciones(
                request.observaciones().trim()
        );
        actividad.setFechaFinalizacion(LocalDateTime.now());

        actividadRepository.saveAndFlush(actividad);
    }

    private void crearActividad(
            DemandaFlujo flujo,
            DemandaActividadConfig config,
            String responsable) {

        DemandaActividad nueva = new DemandaActividad();

        nueva.setFlujo(flujo);
        nueva.setCodigo(config.getCodigo());
        nueva.setNombre(config.getNombre());
        boolean asignada = responsable != null && !responsable.isBlank();
        nueva.setEstado(asignada ? PENDIENTE : PENDIENTE_ASIGNACION);
        nueva.setResponsable(asignada ? responsable.trim() : null);

        actividadRepository.saveAndFlush(nueva);
    }

    private void actualizarFlujo(
            DemandaFlujo flujo,
            Iniciativa iniciativa,
            int fase,
            String actividad,
            String estado) {

        flujo.setFaseActual(fase);
        flujo.setActividadActual(actividad);
        flujo.setEstado(estado);

        iniciativa.setEstado(estado);

        flujoRepository.saveAndFlush(flujo);
        iniciativaRepository.save(iniciativa);
    }

    private void actualizarReferenciaFlujo(
            DemandaFlujo flujo,
            Iniciativa iniciativa) {

        List<DemandaActividad> pendientes = new ArrayList<>(
                actividadRepository.findByFlujoIdAndEstado(
                        flujo.getId(), PENDIENTE));
        pendientes.addAll(actividadRepository.findByFlujoIdAndEstado(
                flujo.getId(), PENDIENTE_ASIGNACION));

        if (pendientes.isEmpty()) {
            flujo.setEstado("PENDIENTE_CONFIGURACION");
            iniciativa.setEstado("PENDIENTE_CONFIGURACION");
        } else {
            DemandaActividad referencia = pendientes.stream()
                    .min(Comparator
                            .comparingInt((DemandaActividad a) ->
                                    obtenerConfig(a.getCodigo()).getFase())
                            .thenComparing(DemandaActividad::getCodigo))
                    .orElseThrow();

            flujo.setFaseActual(
                    obtenerConfig(referencia.getCodigo()).getFase());
            flujo.setActividadActual(referencia.getCodigo());
            flujo.setEstado("EN_GESTION");
            iniciativa.setEstado("EN_GESTION");
        }

        flujoRepository.saveAndFlush(flujo);
        iniciativaRepository.save(iniciativa);
    }

    // =====================================================
    // RESPUESTA
    // =====================================================

    private SolicitudDemandaResponse construirRespuesta(
            Iniciativa iniciativa,
            DemandaFlujo flujo) {

        List<SolicitudDemandaResponse.ActividadResponse> actividades =
                actividadRepository
                        .findByFlujoIdOrderByFechaCreacionAsc(
                                flujo.getId()
                        )
                        .stream()
                        .map(a ->
                                new SolicitudDemandaResponse.ActividadResponse(
                                        a.getId(),
                                        a.getCodigo(),
                                        a.getNombre(),
                                        a.getEstado(),
                                        a.getResponsable()
                                )
                        )
                        .toList();

        return new SolicitudDemandaResponse(
                iniciativa.getId(),
                iniciativa.getWo(),
                iniciativa.getNombreWo(),
                iniciativa.getUsuarioSolicitante(),
                flujo.getEstado(),
                flujo.getFaseActual(),
                flujo.getActividadActual(),
                actividades
        );
    }

    private ResponseStatusException conflicto(String mensaje) {
        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                mensaje
        );
    }
}
