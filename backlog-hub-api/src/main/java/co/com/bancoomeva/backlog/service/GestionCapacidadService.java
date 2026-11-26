package co.com.bancoomeva.backlog.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import co.com.bancoomeva.backlog.dto.GestionCapacidadDTO;
import co.com.bancoomeva.backlog.dto.ResumenCapacidadRolDTO;
import co.com.bancoomeva.backlog.model.ActividadIniciativa;
import co.com.bancoomeva.backlog.model.CapacidadTalento;
import co.com.bancoomeva.backlog.repository.ActividadIniciativaRepository;
import co.com.bancoomeva.backlog.repository.CapacidadTalentoRepository;

@Service
public class GestionCapacidadService
        implements IGestionCapacidadService {

    private final CapacidadTalentoRepository
        capacidadRepository;

    private final ActividadIniciativaRepository
        actividadIniciativaRepository;

    public GestionCapacidadService(
            CapacidadTalentoRepository capacidadRepository,
            ActividadIniciativaRepository actividadIniciativaRepository
    ) {

        this.capacidadRepository =
            capacidadRepository;

        this.actividadIniciativaRepository =
            actividadIniciativaRepository;
    }

    // =========================================================
    // DETALLE COMPLETO POR PERIODO
    //
    // OPTIMIZADO:
    //
    // 1. Consulta todas las capacidades del periodo.
    // 2. Consulta todas las actividades del sprint.
    // 3. Agrupa las actividades por talento en memoria.
    // 4. Construye los resultados sin volver a consultar BD.
    //
    // Esto elimina el problema N+1.
    // =========================================================

    @Override
    public List<GestionCapacidadDTO>
        obtenerPorPeriodo(String periodo) {

        // =====================================================
        // 1. CAPACIDADES DEL PERIODO
        // =====================================================

        List<CapacidadTalento> capacidades =
            capacidadRepository.findByPeriodo(
                periodo
            );

        // =====================================================
        // 2. TODAS LAS ACTIVIDADES DEL SPRINT
        // =====================================================

        List<ActividadIniciativa> actividades =
            actividadIniciativaRepository
                .findByIniciativaSprintIgnoreCase(
                    periodo
                );

        // =====================================================
        // 3. AGRUPAR ACTIVIDADES POR TALENTO
        // =====================================================

        Map<Long, List<ActividadIniciativa>>
            actividadesPorTalento =
                actividades
                    .stream()
                    .filter(
                        actividad ->
                            actividad.getTalento() != null
                            &&
                            actividad
                                .getTalento()
                                .getId() != null
                    )
                    .collect(
                        Collectors.groupingBy(
                            actividad ->
                                actividad
                                    .getTalento()
                                    .getId()
                        )
                    );

        // =====================================================
        // 4. CONSTRUIR RESULTADOS
        //
        // Ya no ejecutamos consultas dentro del map.
        // =====================================================

        return capacidades
            .stream()
            .map(
                capacidad -> {

                    Long talentoId =
                        capacidad
                            .getTalento()
                            .getId();

                    List<ActividadIniciativa>
                        actividadesTalento =
                            actividadesPorTalento
                                .getOrDefault(
                                    talentoId,
                                    Collections.emptyList()
                                );

                    return construirResultado(
                        capacidad,
                        periodo,
                        actividadesTalento
                    );
                }
            )
            .toList();
    }

    // =========================================================
    // DETALLE POR PERSONA
    //
    // Para consultar una sola persona sí tiene sentido hacer
    // una consulta específica.
    // =========================================================

    @Override
    public GestionCapacidadDTO
        obtenerPorTalentoYPeriodo(
            Long talentoId,
            String periodo
        ) {

        CapacidadTalento capacidad =
            capacidadRepository
                .findByTalentoIdAndPeriodo(
                    talentoId,
                    periodo
                )
                .orElseThrow(
                    () -> new RuntimeException(
                        "No existe capacidad registrada "
                        + "para el talento "
                        + talentoId
                        + " en el periodo "
                        + periodo
                    )
                );

        List<ActividadIniciativa> actividades =
            actividadIniciativaRepository
                .findByTalentoIdAndIniciativaSprintIgnoreCase(
                    talentoId,
                    periodo
                );

        return construirResultado(
            capacidad,
            periodo,
            actividades
        );
    }

    // =========================================================
    // RESUMEN EJECUTIVO AGRUPADO POR ROL
    // =========================================================

    @Override
    public List<ResumenCapacidadRolDTO>
        obtenerResumenPorRol(
            String periodo
        ) {

        List<GestionCapacidadDTO> detalle =
            obtenerPorPeriodo(
                periodo
            );

        Map<String, List<GestionCapacidadDTO>>
            agrupadoPorRol =
                detalle
                    .stream()
                    .collect(
                        Collectors.groupingBy(
                            dto ->
                                dto.getRol() != null
                                    ? dto.getRol()
                                    : "SIN_ROL"
                        )
                    );

        return agrupadoPorRol
            .entrySet()
            .stream()
            .map(
                entry ->
                    construirResumenRol(
                        periodo,
                        entry.getKey(),
                        entry.getValue()
                    )
            )
            .sorted(
                (a, b) ->
                    b.getPorcentajeUtilizacion()
                        .compareTo(
                            a.getPorcentajeUtilizacion()
                        )
            )
            .toList();
    }

    // =========================================================
    // CONSTRUIR RESULTADO INDIVIDUAL
    //
    // IMPORTANTE:
    // Este método YA NO consulta la base de datos.
    // Recibe las actividades previamente cargadas.
    // =========================================================

    private GestionCapacidadDTO construirResultado(
            CapacidadTalento capacidad,
            String periodo,
            List<ActividadIniciativa> actividades
    ) {

        Long talentoId =
            capacidad
                .getTalento()
                .getId();

        // =====================================================
        // ESFUERZO ASIGNADO
        // =====================================================

        BigDecimal esfuerzoAsignado =
            actividades
                .stream()
                .map(
                    ActividadIniciativa::
                        getHorasEstimadas
                )
                .filter(
                    valor ->
                        valor != null
                )
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );

        // =====================================================
        // CAPACIDAD INSTALADA
        // =====================================================

        BigDecimal capacidadInstalada =
            capacidad.getHorasDisponibles();

        if (capacidadInstalada == null) {

            capacidadInstalada =
                BigDecimal.ZERO;
        }

        // =====================================================
        // CAPACIDAD DISPONIBLE
        // =====================================================

        BigDecimal capacidadDisponible =
            capacidadInstalada.subtract(
                esfuerzoAsignado
            );

        // =====================================================
        // PORCENTAJE DE UTILIZACIÓN
        // =====================================================

        BigDecimal porcentajeUtilizacion =
            calcularPorcentaje(
                esfuerzoAsignado,
                capacidadInstalada
            );

        // =====================================================
        // TOTAL INICIATIVAS DIFERENTES
        // =====================================================

        int totalIniciativas =
            (int) actividades
                .stream()
                .filter(
                    actividad ->
                        actividad.getIniciativa() != null
                        &&
                        actividad
                            .getIniciativa()
                            .getId() != null
                )
                .map(
                    actividad ->
                        actividad
                            .getIniciativa()
                            .getId()
                )
                .distinct()
                .count();

        // =====================================================
        // DTO
        // =====================================================

        GestionCapacidadDTO dto =
            new GestionCapacidadDTO();

        dto.setTalentoId(
            talentoId
        );

        dto.setTalento(
            capacidad
                .getTalento()
                .getNombre()
        );

        dto.setRol(
            capacidad
                .getTalento()
                .getRol()
        );

        dto.setPeriodo(
            periodo
        );

        dto.setCapacidadInstalada(
            capacidadInstalada
        );

        dto.setEsfuerzoAsignado(
            esfuerzoAsignado
        );

        dto.setCapacidadDisponible(
            capacidadDisponible
        );

        dto.setPorcentajeUtilizacion(
            porcentajeUtilizacion
        );

        dto.setTotalIniciativas(
            totalIniciativas
        );

        return dto;
    }

    // =========================================================
    // CONSTRUIR RESUMEN POR ROL
    // =========================================================

    private ResumenCapacidadRolDTO construirResumenRol(
            String periodo,
            String rol,
            List<GestionCapacidadDTO> personas
    ) {

        BigDecimal capacidadInstalada =
            personas
                .stream()
                .map(
                    GestionCapacidadDTO::
                        getCapacidadInstalada
                )
                .filter(
                    valor ->
                        valor != null
                )
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );

        BigDecimal esfuerzoAsignado =
            personas
                .stream()
                .map(
                    GestionCapacidadDTO::
                        getEsfuerzoAsignado
                )
                .filter(
                    valor ->
                        valor != null
                )
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );

        BigDecimal capacidadDisponible =
            capacidadInstalada.subtract(
                esfuerzoAsignado
            );

        BigDecimal porcentajeUtilizacion =
            calcularPorcentaje(
                esfuerzoAsignado,
                capacidadInstalada
            );

        int totalIniciativas =
            personas
                .stream()
                .map(
                    GestionCapacidadDTO::
                        getTotalIniciativas
                )
                .filter(
                    valor ->
                        valor != null
                )
                .mapToInt(
                    Integer::intValue
                )
                .sum();

        ResumenCapacidadRolDTO dto =
            new ResumenCapacidadRolDTO();

        dto.setPeriodo(
            periodo
        );

        dto.setRol(
            rol
        );

        dto.setCapacidadInstalada(
            capacidadInstalada
        );

        dto.setEsfuerzoAsignado(
            esfuerzoAsignado
        );

        dto.setCapacidadDisponible(
            capacidadDisponible
        );

        dto.setPorcentajeUtilizacion(
            porcentajeUtilizacion
        );

        dto.setTotalPersonas(
            personas.size()
        );

        dto.setTotalIniciativas(
            totalIniciativas
        );

        dto.setEstadoCapacidad(
            determinarEstadoCapacidad(
                porcentajeUtilizacion
            )
        );

        return dto;
    }

    // =========================================================
    // ESTADO DE CAPACIDAD
    // =========================================================

    private String determinarEstadoCapacidad(
            BigDecimal porcentaje
    ) {

        if (
            porcentaje.compareTo(
                BigDecimal.valueOf(100)
            ) > 0
        ) {

            return "SOBRECARGADO";
        }

        if (
            porcentaje.compareTo(
                BigDecimal.valueOf(85)
            ) >= 0
        ) {

            return "ALTA_UTILIZACION";
        }

        if (
            porcentaje.compareTo(
                BigDecimal.valueOf(60)
            ) >= 0
        ) {

            return "UTILIZACION_NORMAL";
        }

        return "CAPACIDAD_DISPONIBLE";
    }

    // =========================================================
    // CALCULAR PORCENTAJE
    // =========================================================

    private BigDecimal calcularPorcentaje(
            BigDecimal esfuerzo,
            BigDecimal capacidad
    ) {

        if (
            capacidad == null
            ||
            capacidad.compareTo(
                BigDecimal.ZERO
            ) <= 0
        ) {

            return BigDecimal.ZERO;
        }

        return esfuerzo
            .multiply(
                BigDecimal.valueOf(100)
            )
            .divide(
                capacidad,
                2,
                RoundingMode.HALF_UP
            );
    }
}