package co.com.bancoomeva.backlog.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.com.bancoomeva.backlog.dto.SeguimientoRequest;
import co.com.bancoomeva.backlog.dto.SeguimientoResponse;
import co.com.bancoomeva.backlog.model.EtapaIniciativa;
import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.model.Seguimiento;
import co.com.bancoomeva.backlog.repository.EtapaIniciativaRepository;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;
import co.com.bancoomeva.backlog.repository.SeguimientoRepository;

@Service
public class SeguimientoService
    implements ISeguimientoService {

    // =========================================================
    // REPOSITORIES
    // =========================================================

    private final IniciativaRepository
        iniciativaRepository;

    private final SeguimientoRepository
        seguimientoRepository;

    private final EtapaIniciativaRepository
        etapaRepository;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public SeguimientoService(
        IniciativaRepository iniciativaRepository,
        SeguimientoRepository seguimientoRepository,
        EtapaIniciativaRepository etapaRepository
    ) {

        this.iniciativaRepository =
            iniciativaRepository;

        this.seguimientoRepository =
            seguimientoRepository;

        this.etapaRepository =
            etapaRepository;
    }


    // =========================================================
    // CREAR SEGUIMIENTO
    // =========================================================

    @Override
    @Transactional
    public SeguimientoResponse crear(
        Long iniciativaId,
        SeguimientoRequest request,
        String usuario
    ) {

        // -----------------------------------------------------
        // VALIDACIONES
        // -----------------------------------------------------

        if (
            request.getComentario() == null ||
            request.getComentario().trim().isEmpty()
        ) {

            throw new IllegalArgumentException(
                "El comentario del seguimiento es obligatorio."
            );
        }


        // -----------------------------------------------------
        // BUSCAR INICIATIVA
        // -----------------------------------------------------

        Iniciativa iniciativa =
            iniciativaRepository
                .findById(iniciativaId)
                .orElseThrow(
                    () ->
                        new IllegalArgumentException(
                            "No existe la iniciativa con id: "
                            + iniciativaId
                        )
                );


        String estadoAnterior =
            iniciativa.getEstado();


        String estadoNuevo =
            normalizarEstadoNuevo(
                request.getEstadoNuevo(),
                estadoAnterior
            );


        if (
            estadoNuevo == null ||
            estadoNuevo.isBlank()
        ) {

            throw new IllegalArgumentException(
                "La iniciativa no tiene un estado válido."
            );
        }


        boolean cambioEstado =
            estadoAnterior == null ||
            !estadoAnterior.equals(
                estadoNuevo
            );


        LocalDateTime ahora =
            LocalDateTime.now();


        // -----------------------------------------------------
        // OBTENER ETAPA ACTIVA
        // -----------------------------------------------------

        EtapaIniciativa etapaActiva =
            etapaRepository
                .findByIniciativaIdAndActivaTrue(
                    iniciativaId
                )
                .orElse(null);


        /*
         * Las iniciativas existentes fueron cargadas antes
         * de crear el nuevo modelo EtapaIniciativa.
         *
         * Por eso es normal que inicialmente no exista
         * una etapa activa.
         */
        if (etapaActiva == null) {

            etapaActiva =
                crearEtapaInicial(
                    iniciativa,
                    estadoAnterior != null
                        ? estadoAnterior
                        : estadoNuevo,
                    ahora
                );
        }


        // -----------------------------------------------------
        // CAMBIO DE ESTADO
        // -----------------------------------------------------

        if (cambioEstado) {

            // Cerramos la etapa anterior.

            etapaActiva.setFechaCierre(
                ahora
            );

            etapaActiva.setActiva(
                false
            );

            etapaActiva.setEstadoCumplimiento(
                calcularCumplimiento(
                    etapaActiva,
                    ahora
                )
            );

            etapaRepository.save(
                etapaActiva
            );


            // Actualizamos el estado actual de la iniciativa.

            iniciativa.setEstado(
                estadoNuevo
            );

            iniciativaRepository.save(
                iniciativa
            );


            // Abrimos la nueva etapa.

            etapaActiva =
                crearNuevaEtapa(
                    iniciativa,
                    estadoNuevo,
                    request,
                    ahora
                );

        } else {

            /*
             * No hubo transición.
             *
             * El comentario simplemente pertenece
             * a la etapa actual.
             *
             * Si la etapa todavía no tenía planificación,
             * permitimos complementarla.
             */

            actualizarPlanificacionSiAplica(
                etapaActiva,
                request
            );

            etapaRepository.save(
                etapaActiva
            );
        }


        // -----------------------------------------------------
        // CREAR SEGUIMIENTO
        // -----------------------------------------------------

        Seguimiento seguimiento =
            new Seguimiento();

        seguimiento.setIniciativa(
            iniciativa
        );

        seguimiento.setEtapaIniciativa(
            etapaActiva
        );

        seguimiento.setEstadoAnterior(
            estadoAnterior
        );

        seguimiento.setEstadoNuevo(
            estadoNuevo
        );

        seguimiento.setComentario(
            request
                .getComentario()
                .trim()
        );

        seguimiento.setUsuario(
            usuario
        );


        Seguimiento guardado =
            seguimientoRepository.save(
                seguimiento
            );


        return convertirResponse(
            guardado
        );
    }


    // =========================================================
    // LISTAR HISTORIAL
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<SeguimientoResponse>
        listarPorIniciativa(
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


        return seguimientoRepository
            .findByIniciativaIdOrderByCreatedAtDesc(
                iniciativaId
            )
            .stream()
            .map(
                this::convertirResponse
            )
            .toList();
    }


    // =========================================================
    // CREAR ETAPA INICIAL
    // =========================================================

    private EtapaIniciativa crearEtapaInicial(
        Iniciativa iniciativa,
        String estado,
        LocalDateTime ahora
    ) {

        EtapaIniciativa etapa =
            new EtapaIniciativa();

        etapa.setIniciativa(
            iniciativa
        );

        etapa.setEstado(
            estado
        );

        etapa.setFechaInicio(
            ahora
        );

        etapa.setResponsable(
            determinarResponsable(
                iniciativa,
                estado
            )
        );

        etapa.setActiva(
            true
        );

        etapa.setEstadoCumplimiento(
            "EN_TIEMPO"
        );


        return etapaRepository.save(
            etapa
        );
    }


    // =========================================================
    // CREAR NUEVA ETAPA
    // =========================================================

    private EtapaIniciativa crearNuevaEtapa(
        Iniciativa iniciativa,
        String estado,
        SeguimientoRequest request,
        LocalDateTime ahora
    ) {

        EtapaIniciativa nuevaEtapa =
            new EtapaIniciativa();

        nuevaEtapa.setIniciativa(
            iniciativa
        );

        nuevaEtapa.setEstado(
            estado
        );

        nuevaEtapa.setFechaInicio(
            ahora
        );

        nuevaEtapa.setActiva(
            true
        );

        nuevaEtapa.setEstadoCumplimiento(
            "EN_TIEMPO"
        );


        // -----------------------------------------------------
        // RESPONSABLE
        // -----------------------------------------------------

        String responsable =
            request.getResponsable();


        if (
            responsable == null ||
            responsable.isBlank()
        ) {

            responsable =
                determinarResponsable(
                    iniciativa,
                    estado
                );
        }


        nuevaEtapa.setResponsable(
            responsable
        );


        // -----------------------------------------------------
        // PLANIFICACIÓN TEMPORAL
        // -----------------------------------------------------

        Integer dias =
            request.getDiasPlanificados();


        if (
            dias != null &&
            dias > 0
        ) {

            nuevaEtapa.setDiasPlanificados(
                dias
            );

            nuevaEtapa.setFechaObjetivo(
                ahora.plusDays(
                    dias
                )
            );
        }


        return etapaRepository.save(
            nuevaEtapa
        );
    }


    // =========================================================
    // COMPLETAR PLANIFICACIÓN DE ETAPA EXISTENTE
    // =========================================================

    private void actualizarPlanificacionSiAplica(
        EtapaIniciativa etapa,
        SeguimientoRequest request
    ) {

        if (
            etapa.getDiasPlanificados() == null &&
            request.getDiasPlanificados() != null &&
            request.getDiasPlanificados() > 0
        ) {

            etapa.setDiasPlanificados(
                request.getDiasPlanificados()
            );

            etapa.setFechaObjetivo(
                etapa
                    .getFechaInicio()
                    .plusDays(
                        request
                            .getDiasPlanificados()
                    )
            );
        }


        if (
            request.getResponsable() != null &&
            !request
                .getResponsable()
                .isBlank()
        ) {

            etapa.setResponsable(
                request.getResponsable()
            );
        }
    }


    // =========================================================
    // RESPONSABLE SEGÚN ETAPA
    // =========================================================

    private String determinarResponsable(
        Iniciativa iniciativa,
        String estado
    ) {

        if (estado == null) {

            return iniciativa
                .getIngenieroSoluciones();
        }


        String valor =
            estado.toLowerCase();


        /*
         * Primera aproximación.
         *
         * Después esto lo sacaremos a configuración
         * para no tener reglas operativas quemadas.
         */

        if (
            valor.contains(
                "requerimiento"
            )
        ) {

            return primerValor(
                iniciativa
                    .getIngenieroRequerimientos(),

                iniciativa
                    .getIngenieroRqm(),

                iniciativa
                    .getIngenieroSoluciones()
            );
        }


        if (
            valor.contains(
                "diseño"
            )
        ) {

            return primerValor(
                iniciativa
                    .getExpertoTecnico(),

                iniciativa
                    .getIngenieroSoluciones()
            );
        }


        if (
            valor.contains(
                "desarrollo"
            )
        ) {

            return primerValor(
                iniciativa
                    .getAliadoDesarrollo(),

                iniciativa
                    .getIngenieroSoluciones()
            );
        }


        if (
            valor.contains("pruebas") ||
            valor.contains("qa")
        ) {

            return primerValor(
                iniciativa
                    .getAliadoCalidad(),

                iniciativa
                    .getCasaQa(),

                iniciativa
                    .getIngenieroSoluciones()
            );
        }


        return iniciativa
            .getIngenieroSoluciones();
    }


    // =========================================================
    // PRIMER VALOR NO VACÍO
    // =========================================================

    private String primerValor(
        String... valores
    ) {

        for (
            String valor : valores
        ) {

            if (
                valor != null &&
                !valor.isBlank()
            ) {

                return valor;
            }
        }


        return null;
    }


    // =========================================================
    // ESTADO NUEVO
    // =========================================================

    private String normalizarEstadoNuevo(
        String solicitado,
        String actual
    ) {

        if (
            solicitado == null ||
            solicitado.isBlank()
        ) {

            return actual;
        }


        return solicitado.trim();
    }


    // =========================================================
    // CUMPLIMIENTO
    // =========================================================

    private String calcularCumplimiento(
        EtapaIniciativa etapa,
        LocalDateTime fechaCierre
    ) {

        if (
            etapa.getFechaObjetivo() == null
        ) {

            return "SIN_PLANIFICACION";
        }


        if (
            fechaCierre.isAfter(
                etapa.getFechaObjetivo()
            )
        ) {

            return "VENCIDA";
        }


        return "CUMPLIDA";
    }


    // =========================================================
    // ENTITY -> RESPONSE
    // =========================================================

    private SeguimientoResponse convertirResponse(
        Seguimiento seguimiento
    ) {

        SeguimientoResponse response =
            new SeguimientoResponse();

        response.setId(
            seguimiento.getId()
        );

        response.setIniciativaId(
            seguimiento
                .getIniciativa()
                .getId()
        );

        if (
            seguimiento
                .getEtapaIniciativa() != null
        ) {

            response.setEtapaIniciativaId(
                seguimiento
                    .getEtapaIniciativa()
                    .getId()
            );
        }

        response.setEstadoAnterior(
            seguimiento
                .getEstadoAnterior()
        );

        response.setEstadoNuevo(
            seguimiento
                .getEstadoNuevo()
        );

        response.setComentario(
            seguimiento
                .getComentario()
        );

        response.setUsuario(
            seguimiento
                .getUsuario()
        );

        response.setCreatedAt(
            seguimiento
                .getCreatedAt()
        );


        return response;
    }
}