package co.com.bancoomeva.backlog.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import co.com.bancoomeva.backlog.dto.DemandaCapacidadRolDTO;
import co.com.bancoomeva.backlog.model.CapacidadTalento;
import co.com.bancoomeva.backlog.model.EsfuerzoIniciativa;
import co.com.bancoomeva.backlog.repository.CapacidadTalentoRepository;
import co.com.bancoomeva.backlog.repository.EsfuerzoIniciativaRepository;

@Service
public class DemandaCapacidadService {

    private final CapacidadTalentoRepository
        capacidadRepository;

    private final EsfuerzoIniciativaRepository
        esfuerzoRepository;

    public DemandaCapacidadService(
        CapacidadTalentoRepository capacidadRepository,
        EsfuerzoIniciativaRepository esfuerzoRepository
    ) {
        this.capacidadRepository =
            capacidadRepository;

        this.esfuerzoRepository =
            esfuerzoRepository;
    }

    // =========================================================
    // DEMANDA VS CAPACIDAD POR ROL
    // =========================================================

    public List<DemandaCapacidadRolDTO>
        obtenerPorPeriodo(
            String periodo
        ) {

        List<CapacidadTalento> capacidades =
            capacidadRepository
                .findByPeriodo(periodo);

        List<EsfuerzoIniciativa> esfuerzos =
            esfuerzoRepository
                .findByIniciativaSprintIgnoreCase(
                    periodo
                );

        /*
         * Usamos los roles encontrados tanto en capacidad
         * como en esfuerzo.
         *
         * Así no desaparece un rol que tenga demanda pero
         * todavía no tenga capacidad configurada.
         */
        Set<String> roles =
            new LinkedHashSet<>();

        capacidades.forEach(
            capacidad -> {

                if (
                    capacidad.getTalento() != null
                    &&
                    capacidad.getTalento().getRol() != null
                ) {
                    roles.add(
                        capacidad
                            .getTalento()
                            .getRol()
                            .trim()
                            .toUpperCase()
                    );
                }
            }
        );

        esfuerzos.forEach(
            esfuerzo -> {

                if (esfuerzo.getRol() != null) {

                    roles.add(
                        esfuerzo
                            .getRol()
                            .trim()
                            .toUpperCase()
                    );
                }
            }
        );

        List<DemandaCapacidadRolDTO> resultado =
            new ArrayList<>();

        for (String rol : roles) {

            resultado.add(
                construirResultadoRol(
                    periodo,
                    rol,
                    capacidades,
                    esfuerzos
                )
            );
        }

        /*
         * Los roles con mayor utilización aparecen primero.
         */
        resultado.sort(
            (a, b) ->
                b.getPorcentajeUtilizacion()
                    .compareTo(
                        a.getPorcentajeUtilizacion()
                    )
        );

        return resultado;
    }

    // =========================================================
    // CONSTRUIR MÉTRICA DE UN ROL
    // =========================================================

    private DemandaCapacidadRolDTO
        construirResultadoRol(
            String periodo,
            String rol,
            List<CapacidadTalento> capacidades,
            List<EsfuerzoIniciativa> esfuerzos
        ) {

        BigDecimal capacidadInstalada =
            capacidades
                .stream()
                .filter(
                    capacidad ->
                        capacidad.getTalento() != null
                        &&
                        capacidad
                            .getTalento()
                            .getRol() != null
                        &&
                        capacidad
                            .getTalento()
                            .getRol()
                            .equalsIgnoreCase(rol)
                )
                .map(
                    CapacidadTalento::
                        getHorasDisponibles
                )
                .filter(
                    horas -> horas != null
                )
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );

        BigDecimal demandaHoras =
            esfuerzos
                .stream()
                .filter(
                    esfuerzo ->
                        esfuerzo.getRol() != null
                        &&
                        esfuerzo
                            .getRol()
                            .equalsIgnoreCase(rol)
                )
                .map(
                    EsfuerzoIniciativa::
                        getHorasEstimadas
                )
                .filter(
                    horas -> horas != null
                )
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );

        /*
         * Positivo = todavía hay capacidad.
         * Negativo = tenemos déficit.
         */
        BigDecimal brechaHoras =
            capacidadInstalada.subtract(
                demandaHoras
            );

        BigDecimal utilizacion =
            calcularPorcentaje(
                demandaHoras,
                capacidadInstalada
            );

        /*
         * Cobertura:
         *
         * capacidad / demanda * 100
         *
         * Ejemplo:
         * demanda = 100
         * capacidad = 80
         * cobertura = 80%
         */
        BigDecimal cobertura;

        if (
            demandaHoras.compareTo(
                BigDecimal.ZERO
            ) <= 0
        ) {

            cobertura =
                BigDecimal.valueOf(100);

        } else {

            cobertura =
                calcularPorcentaje(
                    capacidadInstalada,
                    demandaHoras
                );
        }

        Set<Long> personas =
            new HashSet<>();

        capacidades
            .stream()
            .filter(
                capacidad ->
                    capacidad.getTalento() != null
                    &&
                    capacidad
                        .getTalento()
                        .getRol() != null
                    &&
                    capacidad
                        .getTalento()
                        .getRol()
                        .equalsIgnoreCase(rol)
            )
            .forEach(
                capacidad ->
                    personas.add(
                        capacidad
                            .getTalento()
                            .getId()
                    )
            );

        Set<Long> iniciativas =
            new HashSet<>();

        esfuerzos
            .stream()
            .filter(
                esfuerzo ->
                    esfuerzo.getRol() != null
                    &&
                    esfuerzo
                        .getRol()
                        .equalsIgnoreCase(rol)
                    &&
                    esfuerzo.getIniciativa() != null
            )
            .forEach(
                esfuerzo ->
                    iniciativas.add(
                        esfuerzo
                            .getIniciativa()
                            .getId()
                    )
            );

        DemandaCapacidadRolDTO dto =
            new DemandaCapacidadRolDTO();

        dto.setPeriodo(
            periodo
        );

        dto.setRol(
            rol
        );

        dto.setCapacidadInstalada(
            capacidadInstalada
        );

        dto.setDemandaHoras(
            demandaHoras
        );

        dto.setBrechaHoras(
            brechaHoras
        );

        dto.setPorcentajeUtilizacion(
            utilizacion
        );

        dto.setPorcentajeCobertura(
            cobertura
        );

        dto.setTotalPersonas(
            personas.size()
        );

        dto.setTotalIniciativas(
            iniciativas.size()
        );

        dto.setEstadoCapacidad(
            determinarEstado(
                capacidadInstalada,
                demandaHoras,
                utilizacion
            )
        );

        return dto;
    }

    // =========================================================
    // ESTADO
    // =========================================================

    private String determinarEstado(
        BigDecimal capacidad,
        BigDecimal demanda,
        BigDecimal utilizacion
    ) {

        if (
            capacidad.compareTo(
                BigDecimal.ZERO
            ) <= 0
            &&
            demanda.compareTo(
                BigDecimal.ZERO
            ) > 0
        ) {
            return "SIN_CAPACIDAD_CONFIGURADA";
        }

        if (
            utilizacion.compareTo(
                BigDecimal.valueOf(100)
            ) > 0
        ) {
            return "SOBRECARGADO";
        }

        if (
            utilizacion.compareTo(
                BigDecimal.valueOf(85)
            ) >= 0
        ) {
            return "ALTA_UTILIZACION";
        }

        if (
            utilizacion.compareTo(
                BigDecimal.valueOf(60)
            ) >= 0
        ) {
            return "UTILIZACION_NORMAL";
        }

        return "CAPACIDAD_DISPONIBLE";
    }

    // =========================================================
    // PORCENTAJE
    // =========================================================

    private BigDecimal calcularPorcentaje(
        BigDecimal valor,
        BigDecimal total
    ) {

        if (
            total == null
            ||
            total.compareTo(
                BigDecimal.ZERO
            ) <= 0
        ) {
            return BigDecimal.ZERO;
        }

        return valor
            .multiply(
                BigDecimal.valueOf(100)
            )
            .divide(
                total,
                2,
                RoundingMode.HALF_UP
            );
    }
}