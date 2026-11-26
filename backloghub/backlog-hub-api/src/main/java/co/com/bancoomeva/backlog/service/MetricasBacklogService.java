package co.com.bancoomeva.backlog.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import co.com.bancoomeva.backlog.dto.MetricaTamanoDTO;
import co.com.bancoomeva.backlog.dto.MetricasBacklogDTO;
import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;

@Service
public class MetricasBacklogService {

    private final IniciativaRepository
        iniciativaRepository;

    public MetricasBacklogService(
        IniciativaRepository iniciativaRepository
    ) {
        this.iniciativaRepository =
            iniciativaRepository;
    }

    // =========================================================
    // MÉTRICAS DEL BACKLOG POR PERIODO / SPRINT
    // =========================================================

    public MetricasBacklogDTO obtenerPorPeriodo(
        String periodo
    ) {

        List<Iniciativa> iniciativas =
            iniciativaRepository
                .findBySprintIgnoreCase(periodo);

        int totalIniciativas =
            iniciativas.size();

        BigDecimal totalHoras =
            iniciativas
                .stream()
                .map(
                    Iniciativa::getTiempoEstimado
                )
                .filter(
                    valor -> valor != null
                )
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );

        BigDecimal promedioHoras =
            calcularPromedio(
                totalHoras,
                totalIniciativas
            );

        List<MetricaTamanoDTO> metricasTamano =
            construirMetricasTamano(
                iniciativas,
                totalIniciativas,
                totalHoras
            );

        MetricasBacklogDTO resultado =
            new MetricasBacklogDTO();

        resultado.setPeriodo(
            periodo
        );

        resultado.setTotalIniciativas(
            totalIniciativas
        );

        resultado.setTotalHorasBacklog(
            totalHoras
        );

        resultado.setPromedioHorasPorIniciativa(
            promedioHoras
        );

        resultado.setPorTamano(
            metricasTamano
        );

        return resultado;
    }

    // =========================================================
    // AGRUPAR POR TAMAÑO
    // =========================================================

    private List<MetricaTamanoDTO>
        construirMetricasTamano(
            List<Iniciativa> iniciativas,
            int totalIniciativas,
            BigDecimal totalHoras
        ) {

        Map<String, List<Iniciativa>>
            agrupadas =
                new LinkedHashMap<>();

        /*
         * Dejamos un orden estable para que posteriormente
         * Angular pueda pintar S, M y L siempre igual.
         */
        agrupadas.put(
            "S",
            new ArrayList<>()
        );

        agrupadas.put(
            "M",
            new ArrayList<>()
        );

        agrupadas.put(
            "L",
            new ArrayList<>()
        );

        agrupadas.put(
            "SIN_TAMANO",
            new ArrayList<>()
        );

        for (
            Iniciativa iniciativa :
            iniciativas
        ) {

            String tamano =
                normalizarTamano(
                    iniciativa.getTamano()
                );

            agrupadas
                .computeIfAbsent(
                    tamano,
                    key -> new ArrayList<>()
                )
                .add(
                    iniciativa
                );
        }

        List<MetricaTamanoDTO> resultado =
            new ArrayList<>();

        for (
            Map.Entry<
                String,
                List<Iniciativa>
            > entry :
            agrupadas.entrySet()
        ) {

            /*
             * No devolvemos grupos completamente vacíos,
             * excepto S/M/L porque pueden servir al frontend
             * para mantener las gráficas estables.
             */
            if (
                entry.getValue().isEmpty()
                &&
                !entry.getKey().equals("S")
                &&
                !entry.getKey().equals("M")
                &&
                !entry.getKey().equals("L")
            ) {
                continue;
            }

            int cantidad =
                entry
                    .getValue()
                    .size();

            BigDecimal horas =
                entry
                    .getValue()
                    .stream()
                    .map(
                        Iniciativa::
                            getTiempoEstimado
                    )
                    .filter(
                        valor -> valor != null
                    )
                    .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                    );

            MetricaTamanoDTO dto =
                new MetricaTamanoDTO();

            dto.setTamano(
                entry.getKey()
            );

            dto.setCantidad(
                cantidad
            );

            dto.setHoras(
                horas
            );

            dto.setPorcentajeIniciativas(
                calcularPorcentaje(
                    BigDecimal.valueOf(
                        cantidad
                    ),
                    BigDecimal.valueOf(
                        totalIniciativas
                    )
                )
            );

            dto.setPorcentajeHoras(
                calcularPorcentaje(
                    horas,
                    totalHoras
                )
            );

            resultado.add(
                dto
            );
        }

        return resultado;
    }

    // =========================================================
    // NORMALIZAR TAMAÑO
    // =========================================================

    private String normalizarTamano(
        String tamano
    ) {

        if (
            tamano == null ||
            tamano.isBlank()
        ) {
            return "SIN_TAMANO";
        }

        String valor =
            tamano
                .trim()
                .toUpperCase();

        /*
         * Tus datos históricos pueden venir como:
         *
         * S
         * M
         * L
         *
         * o:
         *
         * Pequeño
         * Mediano
         * Grande
         */

        if (
            valor.equals("S")
            ||
            valor.contains("PEQUE")
        ) {
            return "S";
        }

        if (
            valor.equals("M")
            ||
            valor.contains("MEDIAN")
        ) {
            return "M";
        }

        if (
            valor.equals("L")
            ||
            valor.contains("GRANDE")
        ) {
            return "L";
        }

        return valor;
    }

    // =========================================================
    // PROMEDIO
    // =========================================================

    private BigDecimal calcularPromedio(
        BigDecimal total,
        int cantidad
    ) {

        if (
            cantidad <= 0
        ) {
            return BigDecimal.ZERO;
        }

        return total.divide(
            BigDecimal.valueOf(
                cantidad
            ),
            2,
            RoundingMode.HALF_UP
        );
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
                BigDecimal.valueOf(
                    100
                )
            )
            .divide(
                total,
                2,
                RoundingMode.HALF_UP
            );
    }
}