package co.com.bancoomeva.backlog.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.dto.demanda.CrearSolicitudDemandaRequest;
import co.com.bancoomeva.backlog.dto.demanda.CorregirSolicitudDemandaRequest;
import co.com.bancoomeva.backlog.dto.demanda.SolicitudDemandaResponse;
import co.com.bancoomeva.backlog.model.DemandaActividad;
import co.com.bancoomeva.backlog.model.DemandaFlujo;
import co.com.bancoomeva.backlog.model.DemandaSolicitudDetalle;
import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.repository.DemandaActividadRepository;
import co.com.bancoomeva.backlog.repository.DemandaFlujoRepository;
import co.com.bancoomeva.backlog.repository.DemandaLiderEquipoRepository;
import co.com.bancoomeva.backlog.repository.DemandaSolicitudDetalleRepository;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;

@Service
public class SolicitudDemandaService {

    private static final Logger log = LoggerFactory.getLogger(SolicitudDemandaService.class);

    private final IIniciativaService iniciativaService;
    private final IniciativaRepository iniciativaRepository;
    private final DemandaFlujoRepository flujoRepository;
    private final DemandaActividadRepository actividadRepository;
    private final DemandaLiderEquipoRepository liderRepository;
    private final DemandaSolicitudDetalleRepository detalleRepository;

    public SolicitudDemandaService(
            IIniciativaService iniciativaService,
            IniciativaRepository iniciativaRepository,
            DemandaFlujoRepository flujoRepository,
            DemandaActividadRepository actividadRepository,
            DemandaLiderEquipoRepository liderRepository,
            DemandaSolicitudDetalleRepository detalleRepository) {
        this.iniciativaService = iniciativaService;
        this.iniciativaRepository = iniciativaRepository;
        this.flujoRepository = flujoRepository;
        this.actividadRepository = actividadRepository;
        this.liderRepository = liderRepository;
        this.detalleRepository = detalleRepository;
    }

    // ============================================================
    // CREAR SOLICITUD DE DEMANDA SIN GENERAR WO
    // ============================================================
    @Transactional
    public SolicitudDemandaResponse crear(CrearSolicitudDemandaRequest request, String username) {
        validarSolicitud(request);
        validarUsuario(username);

        String frente = request.frente().trim();
        String equipoDestino = request.equipoDestino().trim();
        log.info("[DEMANDA] Creando solicitud. Frente: {}, Equipo destino: {}", frente, equipoDestino);
        String liderFuncional = buscarLiderActivo(equipoDestino);

        Iniciativa iniciativa = new Iniciativa();
        iniciativa.setFrente(frente);
        iniciativa.setClasificacion(request.clasificacion());
        iniciativa.setAreaSolicitante(request.areaSolicitante());
        iniciativa.setUsuarioSolicitante(username.trim());
        iniciativa.setAplicativo(request.aplicativo());
        iniciativa.setNombreWo(request.titulo().trim());
        iniciativa.setDescripcionWo(request.descripcion().trim());
        iniciativa.setResumenNecesidad(request.objetivo());
        iniciativa.setObservaciones(request.justificacion());
        iniciativa.setEstado("PENDIENTE_EVALUACION");

        // Solo cambia esta invocación respecto al servicio original:
        // Demanda guarda la iniciativa sin WO y sin consumir la secuencia.
        Iniciativa creada = iniciativaService.crearSolicitudDemanda(iniciativa);
        log.info("[DEMANDA] Iniciativa creada. ID: {}, WO: {}", creada.getId(), creada.getWo());

        DemandaFlujo flujo = new DemandaFlujo();
        flujo.setIniciativa(creada);
        flujo.setFaseActual(1);
        flujo.setActividadActual("1.2");
        flujo.setEstado("PENDIENTE_EVALUACION");
        DemandaFlujo flujoCreado = flujoRepository.save(flujo);

        DemandaSolicitudDetalle detalle = new DemandaSolicitudDetalle();
        detalle.setIniciativa(creada);
        aplicarDetalleCreacion(detalle, request);
        detalleRepository.save(detalle);

        DemandaActividad documentar = new DemandaActividad();
        documentar.setFlujo(flujoCreado);
        documentar.setCodigo("1.1");
        documentar.setNombre("Documentar necesidad");
        documentar.setResponsable(username.trim());
        documentar.setEstado("COMPLETADA");
        documentar.setFechaFinalizacion(LocalDateTime.now());
        actividadRepository.save(documentar);

        DemandaActividad evaluar = new DemandaActividad();
        evaluar.setFlujo(flujoCreado);
        evaluar.setCodigo("1.2");
        evaluar.setNombre("Evaluar necesidades");
        evaluar.setResponsable(liderFuncional);
        evaluar.setEstado(liderFuncional == null ? "PENDIENTE_ASIGNACION" : "PENDIENTE");
        actividadRepository.save(evaluar);

        log.info("[DEMANDA] Solicitud registrada. ID: {}, WO: {}", creada.getId(), creada.getWo());
        return construirRespuesta(creada, flujoCreado);
    }

    private String buscarLiderActivo(String equipoDestino) {
        if (vacio(equipoDestino)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El equipo destino es obligatorio");
        }
        return liderRepository.findByEquipoDestinoIgnoreCaseAndActivoTrue(equipoDestino.trim())
                .map(lider -> lider.getUsername())
                .filter(usuario -> !vacio(usuario))
                .map(String::trim)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public SolicitudDemandaResponse consultar(Long iniciativaId) {
        validarIniciativaId(iniciativaId);
        Iniciativa iniciativa = iniciativaRepository.findById(iniciativaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No se encontro la solicitud"));
        DemandaFlujo flujo = flujoRepository.findByIniciativaId(iniciativaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La iniciativa no tiene un flujo de demanda"));
        return construirRespuesta(iniciativa, flujo);
    }

    @Transactional
    public SolicitudDemandaResponse corregirYReenviar(
            Long iniciativaId, CorregirSolicitudDemandaRequest request, String username) {
        validarUsuario(username);
        validarIniciativaId(iniciativaId);
        if (request == null || vacio(request.titulo()) || vacio(request.descripcion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El titulo y la descripcion son obligatorios");
        }

        DemandaFlujo flujo = flujoRepository.bloquearPorIniciativaId(iniciativaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe un flujo para esta iniciativa"));
        Iniciativa iniciativa = flujo.getIniciativa();
        if (iniciativa == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El flujo no tiene iniciativa asociada");
        }
        if (iniciativa.getUsuarioSolicitante() == null
                || !iniciativa.getUsuarioSolicitante().equalsIgnoreCase(username.trim())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el solicitante original puede corregir la solicitud");
        }
        if (!"DEVUELTA_A_SOLICITANTE".equals(flujo.getEstado())
                || !"1.1".equals(flujo.getActividadActual())
                || !Integer.valueOf(1).equals(flujo.getFaseActual())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La solicitud no se encuentra pendiente de correccion");
        }

        List<DemandaActividad> correcciones = actividadRepository
                .findByFlujoIdAndEstado(flujo.getId(), "PENDIENTE")
                .stream().filter(a -> "1.1".equals(a.getCodigo())).toList();
        if (correcciones.size() != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No existe una unica actividad de correccion pendiente");
        }
        if (actividadRepository.existsByFlujoIdAndCodigoAndEstado(flujo.getId(), "1.2", "PENDIENTE")
                || actividadRepository.existsByFlujoIdAndCodigoAndEstado(
                        flujo.getId(), "1.2", "PENDIENTE_ASIGNACION")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe una evaluacion 1.2 pendiente");
        }

        DemandaSolicitudDetalle detalle = detalleRepository.findByIniciativaId(iniciativaId)
                .orElseGet(() -> {
                    DemandaSolicitudDetalle nuevo = new DemandaSolicitudDetalle();
                    nuevo.setIniciativa(iniciativa);
                    return nuevo;
                });
        String equipoDestino = detalle.getEquipoDestino();
        String liderFuncional = vacio(equipoDestino) ? null : buscarLiderActivo(equipoDestino);

        iniciativa.setNombreWo(request.titulo().trim());
        iniciativa.setDescripcionWo(request.descripcion().trim());
        iniciativa.setResumenNecesidad(request.objetivo());
        iniciativa.setObservaciones(request.justificacion());
        aplicarDetalleCorreccion(detalle, request);
        detalleRepository.save(detalle);

        DemandaActividad correccion = correcciones.get(0);
        correccion.setEstado("COMPLETADA");
        correccion.setResponsable(username.trim());
        correccion.setFechaFinalizacion(LocalDateTime.now());
        actividadRepository.save(correccion);

        DemandaActividad evaluacion = new DemandaActividad();
        evaluacion.setFlujo(flujo);
        evaluacion.setCodigo("1.2");
        evaluacion.setNombre("Evaluar necesidades");
        evaluacion.setResponsable(liderFuncional);
        evaluacion.setEstado(liderFuncional == null ? "PENDIENTE_ASIGNACION" : "PENDIENTE");
        actividadRepository.save(evaluacion);

        flujo.setActividadActual("1.2");
        flujo.setEstado("PENDIENTE_EVALUACION");
        iniciativa.setEstado("PENDIENTE_EVALUACION");
        iniciativaRepository.save(iniciativa);
        flujoRepository.save(flujo);
        log.info("[DEMANDA] Solicitud corregida y reenviada. Iniciativa: {}", iniciativaId);
        return construirRespuesta(iniciativa, flujo);
    }

    private void aplicarDetalleCreacion(DemandaSolicitudDetalle detalle, CrearSolicitudDemandaRequest request) {
        detalle.setEquipoDestino(request.equipoDestino().trim());
        detalle.setProductOwner(request.productOwner());
        detalle.setCentroCostos(request.centroCostos());
        detalle.setAreasIntervienen(copiarAreas(request.areasIntervienen()));
        detalle.setCriteriosAceptacion(convertirCriterios(request.criteriosAceptacion()));
        detalle.setCriteriosTecnicos(request.criteriosTecnicos());
        detalle.setUrlPrototipo(request.urlPrototipo());
    }

    private void aplicarDetalleCorreccion(DemandaSolicitudDetalle detalle, CorregirSolicitudDemandaRequest request) {
        detalle.setProductOwner(request.productOwner());
        detalle.setCentroCostos(request.centroCostos());
        detalle.setAreasIntervienen(copiarAreas(request.areasIntervienen()));
        detalle.setCriteriosAceptacion(convertirCriterios(request.criteriosAceptacion()));
        detalle.setCriteriosTecnicos(request.criteriosTecnicos());
        detalle.setUrlPrototipo(request.urlPrototipo());
    }

    private List<String> copiarAreas(List<String> areas) {
        return areas == null ? new ArrayList<>() : new ArrayList<>(areas);
    }

    private List<DemandaSolicitudDetalle.CriterioAceptacion> convertirCriterios(
            List<CrearSolicitudDemandaRequest.CriterioAceptacionRequest> criterios) {
        List<DemandaSolicitudDetalle.CriterioAceptacion> resultado = new ArrayList<>();
        if (criterios == null) return resultado;
        for (CrearSolicitudDemandaRequest.CriterioAceptacionRequest criterio : criterios) {
            if (criterio == null) continue;
            resultado.add(new DemandaSolicitudDetalle.CriterioAceptacion(
                    criterio.dado(), criterio.cuando(), criterio.entonces()));
        }
        return resultado;
    }

    private List<CrearSolicitudDemandaRequest.CriterioAceptacionRequest> convertirCriteriosRespuesta(
            List<DemandaSolicitudDetalle.CriterioAceptacion> criterios) {
        List<CrearSolicitudDemandaRequest.CriterioAceptacionRequest> resultado = new ArrayList<>();
        if (criterios == null) return resultado;
        for (DemandaSolicitudDetalle.CriterioAceptacion criterio : criterios) {
            if (criterio == null) continue;
            resultado.add(new CrearSolicitudDemandaRequest.CriterioAceptacionRequest(
                    criterio.getDado(), criterio.getCuando(), criterio.getEntonces()));
        }
        return resultado;
    }

    private String obtenerLiderActivo(String equipoDestino) {
        if (vacio(equipoDestino)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El equipo destino es obligatorio");
        }
        String equipo = equipoDestino.trim();
        log.info("[DEMANDA] Validando lider funcional. Equipo destino: {}", equipo);
        return liderRepository.findByEquipoDestinoIgnoreCaseAndActivoTrue(equipo)
                .map(lider -> lider.getUsername())
                .filter(usuario -> !vacio(usuario))
                .map(String::trim)
                .orElseThrow(() -> {
                    log.warn("[DEMANDA] No existe lider funcional activo para equipo: {}", equipo);
                    return new ResponseStatusException(HttpStatus.CONFLICT,
                            "No existe Lider Funcional activo para el equipo " + equipo);
                });
    }

    private void asignarLider(DemandaActividad actividad, String equipoDestino) {
        actividad.setResponsable(obtenerLiderActivo(equipoDestino));
    }

    private SolicitudDemandaResponse construirRespuesta(Iniciativa iniciativa, DemandaFlujo flujo) {
        List<SolicitudDemandaResponse.ActividadResponse> actividades = actividadRepository
                .findByFlujoIdOrderByFechaCreacionAsc(flujo.getId())
                .stream()
                .map(a -> new SolicitudDemandaResponse.ActividadResponse(
                        a.getId(), a.getCodigo(), a.getNombre(), a.getEstado(), a.getResponsable()))
                .toList();

        DemandaSolicitudDetalle detalle = detalleRepository.findByIniciativaId(iniciativa.getId())
                .orElse(null);
        if (detalle == null) {
            return new SolicitudDemandaResponse(
                    iniciativa.getId(), iniciativa.getWo(), iniciativa.getNombreWo(),
                    iniciativa.getUsuarioSolicitante(), flujo.getEstado(), flujo.getFaseActual(),
                    flujo.getActividadActual(), actividades, null, null, List.of(), List.of(),
                    null, null, iniciativa.getFrente());
        }
        return new SolicitudDemandaResponse(
                iniciativa.getId(), iniciativa.getWo(), iniciativa.getNombreWo(),
                iniciativa.getUsuarioSolicitante(), flujo.getEstado(), flujo.getFaseActual(),
                flujo.getActividadActual(), actividades, detalle.getProductOwner(),
                detalle.getCentroCostos(), copiarAreas(detalle.getAreasIntervienen()),
                convertirCriteriosRespuesta(detalle.getCriteriosAceptacion()),
                detalle.getCriteriosTecnicos(), detalle.getUrlPrototipo(), iniciativa.getFrente());
    }

    private void validarSolicitud(CrearSolicitudDemandaRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El cuerpo de la solicitud es obligatorio");
        }
        if (vacio(request.frente())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El frente es obligatorio");
        }
        if (vacio(request.titulo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El titulo de la solicitud es obligatorio");
        }
        if (vacio(request.descripcion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La descripcion es obligatoria");
        }
        if (vacio(request.equipoDestino())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El equipo destino es obligatorio");
        }
        if (vacio(request.clasificacion())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La clasificacion es obligatoria");
        }
    }

    private void validarUsuario(String username) {
        if (vacio(username)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "No se pudo identificar al usuario autenticado");
        }
    }

    private void validarIniciativaId(Long iniciativaId) {
        if (iniciativaId == null || iniciativaId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Identificador de iniciativa invalido");
        }
    }

    private boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
