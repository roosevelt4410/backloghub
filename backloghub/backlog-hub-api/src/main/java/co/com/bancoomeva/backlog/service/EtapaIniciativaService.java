package co.com.bancoomeva.backlog.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.com.bancoomeva.backlog.dto.EtapaIniciativaResponse;
import co.com.bancoomeva.backlog.model.EtapaIniciativa;
import co.com.bancoomeva.backlog.repository.EtapaIniciativaRepository;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;

@Service
public class EtapaIniciativaService
    implements IEtapaIniciativaService {

    // =========================================================
    // REPOSITORIES
    // =========================================================

    private final EtapaIniciativaRepository
        etapaRepository;

    private final IniciativaRepository
        iniciativaRepository;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public EtapaIniciativaService(
        EtapaIniciativaRepository etapaRepository,
        IniciativaRepository iniciativaRepository
    ) {

        this.etapaRepository =
            etapaRepository;

        this.iniciativaRepository =
            iniciativaRepository;
    }


    // =========================================================
    // HISTORIAL DE ETAPAS
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<EtapaIniciativaResponse>
        listarPorIniciativa(
            Long iniciativaId
        ) {

        validarIniciativa(
            iniciativaId
        );

        return etapaRepository
            .findByIniciativaIdOrderByFechaInicioAsc(
                iniciativaId
            )
            .stream()
            .map(
                this::convertirResponse
            )
            .toList();
    }


    // =========================================================
    // ETAPA ACTUAL
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public EtapaIniciativaResponse
        obtenerEtapaActual(
            Long iniciativaId
        ) {

        validarIniciativa(
            iniciativaId
        );

        EtapaIniciativa etapa =
            etapaRepository
                .findByIniciativaIdAndActivaTrue(
                    iniciativaId
                )
                .orElseThrow(
                    () ->
                        new IllegalArgumentException(
                            "La iniciativa no tiene una etapa activa."
                        )
                );

        return convertirResponse(
            etapa
        );
    }


    // =========================================================
    // VALIDAR INICIATIVA
    // =========================================================

    private void validarIniciativa(
        Long iniciativaId
    ) {

        if (
            !iniciativaRepository
                .existsById(iniciativaId)
        ) {

            throw new IllegalArgumentException(
                "No existe la iniciativa con id: "
                + iniciativaId
            );
        }
    }


    // =========================================================
    // ENTITY -> RESPONSE
    // =========================================================

    private EtapaIniciativaResponse convertirResponse(
        EtapaIniciativa etapa
    ) {

        EtapaIniciativaResponse response =
            new EtapaIniciativaResponse();

        response.setId(
            etapa.getId()
        );

        response.setIniciativaId(
            etapa
                .getIniciativa()
                .getId()
        );

        response.setEstado(
            etapa.getEstado()
        );

        response.setResponsable(
            etapa.getResponsable()
        );

        response.setFechaInicio(
            etapa.getFechaInicio()
        );

        response.setFechaObjetivo(
            etapa.getFechaObjetivo()
        );

        response.setFechaCierre(
            etapa.getFechaCierre()
        );

        response.setDiasPlanificados(
            etapa.getDiasPlanificados()
        );

        response.setActiva(
            etapa.getActiva()
        );


        // =====================================================
        // CUMPLIMIENTO DINÁMICO
        // =====================================================

        calcularControlTemporal(
            etapa,
            response
        );


        return response;
    }


    // =========================================================
    // CONTROL TEMPORAL
    // =========================================================

    private void calcularControlTemporal(
        EtapaIniciativa etapa,
        EtapaIniciativaResponse response
    ) {

        LocalDateTime objetivo =
            etapa.getFechaObjetivo();


        // -----------------------------------------------------
        // SIN PLANIFICACIÓN
        // -----------------------------------------------------

        if (objetivo == null) {

            response.setDiasRestantes(
                null
            );

            response.setDiasRetraso(
                0L
            );

            response.setEstadoCumplimiento(
                etapa.getFechaCierre() != null
                    ? etapa.getEstadoCumplimiento()
                    : "SIN_PLANIFICACION"
            );

            return;
        }


        // -----------------------------------------------------
        // ETAPA CERRADA
        // -----------------------------------------------------

        if (etapa.getFechaCierre() != null) {

            LocalDateTime cierre =
                etapa.getFechaCierre();

            if (cierre.isAfter(objetivo)) {

                long retraso =
                    calcularDias(
                        objetivo,
                        cierre
                    );

                response.setDiasRestantes(
                    0L
                );

                response.setDiasRetraso(
                    retraso
                );

                response.setEstadoCumplimiento(
                    "VENCIDA"
                );

            } else {

                response.setDiasRestantes(
                    0L
                );

                response.setDiasRetraso(
                    0L
                );

                response.setEstadoCumplimiento(
                    "CUMPLIDA"
                );
            }

            return;
        }


        // -----------------------------------------------------
        // ETAPA ACTIVA
        // -----------------------------------------------------

        LocalDateTime ahora =
            LocalDateTime.now();


        if (ahora.isAfter(objetivo)) {

            long retraso =
                calcularDias(
                    objetivo,
                    ahora
                );

            response.setDiasRestantes(
                0L
            );

            response.setDiasRetraso(
                retraso
            );

            response.setEstadoCumplimiento(
                "VENCIDA"
            );

            return;
        }


        long restantes =
            calcularDias(
                ahora,
                objetivo
            );


        response.setDiasRestantes(
            restantes
        );

        response.setDiasRetraso(
            0L
        );


        // =====================================================
        // ALERTA PRÓXIMA A VENCER
        // =====================================================

        if (restantes <= 1) {

            response.setEstadoCumplimiento(
                "POR_VENCER"
            );

        } else {

            response.setEstadoCumplimiento(
                "EN_TIEMPO"
            );
        }
    }


    // =========================================================
    // DIFERENCIA DE DÍAS
    // =========================================================

    private long calcularDias(
        LocalDateTime desde,
        LocalDateTime hasta
    ) {

        long horas =
            ChronoUnit.HOURS.between(
                desde,
                hasta
            );

        if (horas <= 0) {
            return 0;
        }

        /*
         * Redondeamos hacia arriba.
         *
         * Ejemplo:
         *
         * 49 horas -> 3 días
         * 25 horas -> 2 días
         * 24 horas -> 1 día
         * 3 horas  -> 1 día
         */

        return (horas + 23) / 24;
    }
}