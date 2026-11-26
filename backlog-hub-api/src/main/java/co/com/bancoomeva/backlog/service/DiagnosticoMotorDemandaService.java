package co.com.bancoomeva.backlog.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.model.DemandaActividad;
import co.com.bancoomeva.backlog.model.DemandaActividadConfig;
import co.com.bancoomeva.backlog.model.DemandaFlujo;
import co.com.bancoomeva.backlog.repository.DemandaActividadConfigRepository;
import co.com.bancoomeva.backlog.repository.DemandaActividadDependenciaRepository;
import co.com.bancoomeva.backlog.repository.DemandaActividadRepository;
import co.com.bancoomeva.backlog.repository.DemandaFlujoRepository;

@Service
public class DiagnosticoMotorDemandaService {

    private static final String PENDIENTE = "PENDIENTE";
    private static final String COMPLETADA = "COMPLETADA";
    private static final String DEVUELTA = "DEVUELTA";

    private final DemandaFlujoRepository flujoRepository;
    private final DemandaActividadRepository actividadRepository;
    private final DemandaActividadConfigRepository configRepository;
    private final DemandaActividadDependenciaRepository dependenciaRepository;

    public DiagnosticoMotorDemandaService(
            DemandaFlujoRepository flujoRepository,
            DemandaActividadRepository actividadRepository,
            DemandaActividadConfigRepository configRepository,
            DemandaActividadDependenciaRepository dependenciaRepository) {
        this.flujoRepository = flujoRepository;
        this.actividadRepository = actividadRepository;
        this.configRepository = configRepository;
        this.dependenciaRepository = dependenciaRepository;
    }

    @Transactional(readOnly = true)
    public DiagnosticoResponse diagnosticar(Long iniciativaId) {
        if (iniciativaId == null || iniciativaId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Identificador de iniciativa invalido");
        }

        DemandaFlujo flujo = flujoRepository.findByIniciativaId(iniciativaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe flujo para la iniciativa " + iniciativaId));

        List<DemandaActividad> historial = actividadRepository
                .findByFlujoIdOrderByFechaCreacionAsc(flujo.getId());

        Map<String, DemandaActividad> ultimas = new HashMap<>();
        for (DemandaActividad actividad : historial) {
            DemandaActividad anterior = ultimas.get(actividad.getCodigo());
            if (anterior == null || actividad.getId() > anterior.getId()) {
                ultimas.put(actividad.getCodigo(), actividad);
            }
        }

        Map<String, DemandaActividadConfig> configuraciones = new HashMap<>();
        for (DemandaActividadConfig config : configRepository.findAll()) {
            configuraciones.put(config.getCodigo(), config);
        }

        List<ActividadPendiente> pendientes = historial.stream()
                .filter(a -> PENDIENTE.equals(a.getEstado()))
                .sorted(Comparator.comparing(DemandaActividad::getId))
                .map(a -> new ActividadPendiente(
                        a.getId(), a.getCodigo(), a.getNombre(),
                        a.getResponsable(),
                        dependenciasIncompletas(a.getCodigo(), ultimas),
                        !configuraciones.containsKey(a.getCodigo())
                                || configRepository.findByCodigoAndActivoTrue(a.getCodigo()).isEmpty()))
                .toList();

        Set<String> sucesorasCandidatas = new HashSet<>();
        for (DemandaActividad actividad : ultimas.values()) {
            if (COMPLETADA.equals(actividad.getEstado())) {
                sucesorasCandidatas.addAll(dependenciaRepository
                        .buscarCodigosSucesores(actividad.getCodigo()));
            }
        }

        List<Bloqueo> bloqueos = new ArrayList<>();
        List<String> candidatasOrdenadas = sucesorasCandidatas.stream()
                .sorted(this::compararCodigos)
                .toList();

        for (String codigo : candidatasOrdenadas) {
            DemandaActividad ultima = ultimas.get(codigo);
            if (ultima != null && (PENDIENTE.equals(ultima.getEstado())
                    || COMPLETADA.equals(ultima.getEstado()))) {
                continue;
            }

            List<String> faltantes = dependenciasIncompletas(codigo, ultimas);
            DemandaActividadConfig config = configuraciones.get(codigo);

            if (config == null) {
                bloqueos.add(new Bloqueo(codigo, "SIN_CONFIGURACION",
                        "La actividad no existe en el catalogo", faltantes));
            } else if (configRepository.findByCodigoAndActivoTrue(codigo).isEmpty()) {
                bloqueos.add(new Bloqueo(codigo, "INACTIVA",
                        "La actividad esta deshabilitada", faltantes));
            } else if (!faltantes.isEmpty()) {
                bloqueos.add(new Bloqueo(codigo, "ESPERANDO_DEPENDENCIAS",
                        "Faltan actividades predecesoras", faltantes));
            } else if (ultima != null && DEVUELTA.equals(ultima.getEstado())) {
                bloqueos.add(new Bloqueo(codigo, "DEVOLUCION_PENDIENTE",
                        "La ultima ejecucion fue devuelta; requiere ruta de reactivacion",
                        List.of()));
            } else if (ultima == null) {
                bloqueos.add(new Bloqueo(codigo, "LISTA_PARA_ACTIVAR",
                        "Dependencias completas; verificar responsable y activacion",
                        List.of()));
            }
        }

        Map<String, Long> resumen = new LinkedHashMap<>();
        resumen.put("pendientes", (long) pendientes.size());
        resumen.put("bloqueosConfiguracion", bloqueos.stream()
                .filter(b -> "INACTIVA".equals(b.tipo())
                        || "SIN_CONFIGURACION".equals(b.tipo())).count());
        resumen.put("esperandoDependencias", bloqueos.stream()
                .filter(b -> "ESPERANDO_DEPENDENCIAS".equals(b.tipo())).count());
        resumen.put("listasParaActivar", bloqueos.stream()
                .filter(b -> "LISTA_PARA_ACTIVAR".equals(b.tipo())).count());

        return new DiagnosticoResponse(iniciativaId, flujo.getId(),
                flujo.getEstado(), flujo.getFaseActual(),
                flujo.getActividadActual(), resumen, pendientes, bloqueos);
    }

    private List<String> dependenciasIncompletas(
            String codigo, Map<String, DemandaActividad> ultimas) {
        return dependenciaRepository.buscarCodigosPredecesores(codigo)
                .stream()
                .filter(predecesora -> {
                    DemandaActividad ultima = ultimas.get(predecesora);
                    return ultima == null || !COMPLETADA.equals(ultima.getEstado());
                })
                .toList();
    }

    private int compararCodigos(String izquierda, String derecha) {
        String[] a = izquierda.split("\\.");
        String[] b = derecha.split("\\.");
        try {
            int fase = Integer.compare(Integer.parseInt(a[0]),
                    Integer.parseInt(b[0]));
            if (fase != 0) return fase;
            if (a.length > 1 && b.length > 1) {
                return Integer.compare(Integer.parseInt(a[1]),
                        Integer.parseInt(b[1]));
            }
        } catch (NumberFormatException ignored) {
            // Mantener orden alfabetico para codigos no numericos.
        }
        return izquierda.compareTo(derecha);
    }

    public record DiagnosticoResponse(
            Long iniciativaId,
            Long flujoId,
            String estadoFlujo,
            Integer faseActual,
            String actividadActual,
            Map<String, Long> resumen,
            List<ActividadPendiente> actividadesPendientes,
            List<Bloqueo> diagnosticoSucesoras) {}

    public record ActividadPendiente(
            Long id,
            String codigo,
            String nombre,
            String responsable,
            List<String> predecesorasIncompletas,
            boolean configuracionInactiva) {}

    public record Bloqueo(
            String codigo,
            String tipo,
            String descripcion,
            List<String> predecesorasIncompletas) {}
}
