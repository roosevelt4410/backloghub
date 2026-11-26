package co.com.bancoomeva.backlog.service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.model.IniciativaTalento;
import co.com.bancoomeva.backlog.model.Talento;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;
import co.com.bancoomeva.backlog.repository.IniciativaTalentoRepository;
import co.com.bancoomeva.backlog.repository.TalentoRepository;

@Service
public class AsignacionTalentoService
        implements IAsignacionTalentoService {

    private final IniciativaRepository iniciativaRepository;
    private final TalentoRepository talentoRepository;
    private final IniciativaTalentoRepository iniciativaTalentoRepository;

    public AsignacionTalentoService(
            IniciativaRepository iniciativaRepository,
            TalentoRepository talentoRepository,
            IniciativaTalentoRepository iniciativaTalentoRepository
    ) {
        this.iniciativaRepository = iniciativaRepository;
        this.talentoRepository = talentoRepository;
        this.iniciativaTalentoRepository =
                iniciativaTalentoRepository;
    }

    // =========================================================
    // SINCRONIZAR TODAS LAS ASIGNACIONES
    // =========================================================

    @Override
    @Transactional
    public int sincronizarAsignaciones() {

        List<Iniciativa> iniciativas =
                iniciativaRepository.findAll();

        List<Talento> talentos =
                talentoRepository.findAll();

        List<IniciativaTalento> asignaciones =
                iniciativaTalentoRepository.findAll();

        // =====================================================
        // MAPA DE TALENTOS ACTIVOS
        //
        // NOMBRE_NORMALIZADO|ROL
        // =====================================================

        Map<String, Talento> talentosPorNombreRol =
                construirMapaTalentos(talentos);

        // =====================================================
        // MAPA DE ASIGNACIONES EXISTENTES
        //
        // INICIATIVA_ID|ROL|TALENTO_ID
        // =====================================================

        Map<String, IniciativaTalento> mapaAsignaciones =
                construirMapaAsignaciones(asignaciones);

        // =====================================================
        // ASIGNACIONES QUE DEBEN QUEDAR ACTIVAS
        // =====================================================

        Set<String> asignacionesEsperadas =
                new HashSet<>();

        int cambios = 0;

        // =====================================================
        // PROCESAR TODAS LAS INICIATIVAS
        // =====================================================

        for (Iniciativa iniciativa : iniciativas) {

            cambios += procesarRolesIniciativa(
                    iniciativa,
                    talentosPorNombreRol,
                    mapaAsignaciones,
                    asignacionesEsperadas
            );
        }

        // =====================================================
        // DESACTIVAR SOLAMENTE LAS QUE YA NO CORRESPONDEN
        // =====================================================

        for (IniciativaTalento asignacion : asignaciones) {

            String clave =
                    construirClaveAsignacion(
                            asignacion
                                    .getIniciativa()
                                    .getId(),
                            asignacion.getRol(),
                            asignacion
                                    .getTalento()
                                    .getId()
                    );

            if (!asignacionesEsperadas.contains(clave)
                    && Boolean.TRUE.equals(
                            asignacion.getActivo()
                    )) {

                asignacion.setActivo(false);

                iniciativaTalentoRepository.save(
                        asignacion
                );

                cambios++;
            }
        }

        return cambios;
    }

    // =========================================================
    // SINCRONIZAR UNA INICIATIVA POR ID
    // =========================================================

    @Override
    @Transactional
    public int sincronizarIniciativaPorId(
            Long iniciativaId
    ) {

        Iniciativa iniciativa =
                iniciativaRepository
                        .findById(iniciativaId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No se encontró la iniciativa con id "
                                        + iniciativaId
                                )
                        );

        return sincronizarIniciativa(
                iniciativa
        );
    }

    // =========================================================
    // SINCRONIZAR UNA SOLA INICIATIVA
    // =========================================================

    @Transactional
    public int sincronizarIniciativa(
            Iniciativa iniciativa
    ) {

        if (iniciativa == null
                || iniciativa.getId() == null) {

            return 0;
        }

        List<Talento> talentos =
                talentoRepository.findAll();

        List<IniciativaTalento> asignaciones =
                iniciativaTalentoRepository
                        .findByIniciativaId(
                                iniciativa.getId()
                        );

        Map<String, Talento> talentosPorNombreRol =
                construirMapaTalentos(
                        talentos
                );

        Map<String, IniciativaTalento> mapaAsignaciones =
                construirMapaAsignaciones(
                        asignaciones
                );

        Set<String> asignacionesEsperadas =
                new HashSet<>();

        int cambios =
                procesarRolesIniciativa(
                        iniciativa,
                        talentosPorNombreRol,
                        mapaAsignaciones,
                        asignacionesEsperadas
                );

        // =====================================================
        // DESACTIVAR ASIGNACIONES QUE YA NO CORRESPONDEN
        // =====================================================

        for (IniciativaTalento asignacion : asignaciones) {

            String clave =
                    construirClaveAsignacion(
                            asignacion
                                    .getIniciativa()
                                    .getId(),
                            asignacion.getRol(),
                            asignacion
                                    .getTalento()
                                    .getId()
                    );

            if (!asignacionesEsperadas.contains(clave)
                    && Boolean.TRUE.equals(
                            asignacion.getActivo()
                    )) {

                asignacion.setActivo(false);

                iniciativaTalentoRepository.save(
                        asignacion
                );

                cambios++;
            }
        }

        return cambios;
    }

    // =========================================================
    // PROCESAR TODOS LOS ROLES DE UNA INICIATIVA
    // =========================================================

    private int procesarRolesIniciativa(
            Iniciativa iniciativa,
            Map<String, Talento> talentosPorNombreRol,
            Map<String, IniciativaTalento> mapaAsignaciones,
            Set<String> asignacionesEsperadas
    ) {

        int cambios = 0;

        cambios += procesarRol(
                iniciativa,
                iniciativa.getProjectLead(),
                "PROJECT_LEAD",
                talentosPorNombreRol,
                mapaAsignaciones,
                asignacionesEsperadas
        );

        cambios += procesarRol(
                iniciativa,
                iniciativa.getExpertoFuncional(),
                "EXPERTO_FUNCIONAL",
                talentosPorNombreRol,
                mapaAsignaciones,
                asignacionesEsperadas
        );

        cambios += procesarRol(
                iniciativa,
                iniciativa.getExpertoTecnico(),
                "EXPERTO_TECNICO",
                talentosPorNombreRol,
                mapaAsignaciones,
                asignacionesEsperadas
        );

        cambios += procesarRol(
                iniciativa,
                iniciativa.getIngenieroSoluciones(),
                "INGENIERO_SOLUCIONES",
                talentosPorNombreRol,
                mapaAsignaciones,
                asignacionesEsperadas
        );

        cambios += procesarRol(
                iniciativa,
                iniciativa.getIngenieroRequerimientos(),
                "INGENIERO_REQUERIMIENTOS",
                talentosPorNombreRol,
                mapaAsignaciones,
                asignacionesEsperadas
        );

        // =====================================================
        // CAMPO LEGADO
        // =====================================================

        cambios += procesarRol(
                iniciativa,
                iniciativa.getIngenieroRqm(),
                "INGENIERO_RQM",
                talentosPorNombreRol,
                mapaAsignaciones,
                asignacionesEsperadas
        );

        return cambios;
    }

    // =========================================================
    // PROCESAR UN ROL
    // =========================================================

    private int procesarRol(
            Iniciativa iniciativa,
            String nombreTalento,
            String rol,
            Map<String, Talento> talentosPorNombreRol,
            Map<String, IniciativaTalento> mapaAsignaciones,
            Set<String> asignacionesEsperadas
    ) {

        // =====================================================
        // NO HAY PERSONA ASIGNADA
        // =====================================================

        if (nombreTalento == null
                || nombreTalento.isBlank()) {

            return 0;
        }

        String claveTalento =
                construirClaveTalento(
                        nombreTalento,
                        rol
                );

        Talento talento =
                talentosPorNombreRol.get(
                        claveTalento
                );

        // =====================================================
        // LA PERSONA NO EXISTE EN EL CATÁLOGO
        // =====================================================

        if (talento == null) {

            return 0;
        }

        String claveAsignacion =
                construirClaveAsignacion(
                        iniciativa.getId(),
                        rol,
                        talento.getId()
                );

        // =====================================================
        // ESTA ASIGNACIÓN DEBE ESTAR ACTIVA
        // =====================================================

        asignacionesEsperadas.add(
                claveAsignacion
        );

        IniciativaTalento asignacion =
                mapaAsignaciones.get(
                        claveAsignacion
                );

        // =====================================================
        // YA EXISTE
        // =====================================================

        if (asignacion != null) {

            if (Boolean.TRUE.equals(
                    asignacion.getActivo()
            )) {

                // Ya estaba correcta.
                // No existe ningún cambio.
                return 0;
            }

            // Existía históricamente pero estaba inactiva.
            asignacion.setActivo(true);

            iniciativaTalentoRepository.save(
                    asignacion
            );

            return 1;
        }

        // =====================================================
        // NO EXISTE -> CREAR
        // =====================================================

        IniciativaTalento nueva =
                new IniciativaTalento();

        nueva.setIniciativa(
                iniciativa
        );

        nueva.setTalento(
                talento
        );

        nueva.setRol(
                rol
        );

        nueva.setActivo(
                true
        );

        iniciativaTalentoRepository.save(
                nueva
        );

        mapaAsignaciones.put(
                claveAsignacion,
                nueva
        );

        return 1;
    }

    // =========================================================
    // CONSTRUIR MAPA DE TALENTOS
    // =========================================================

    private Map<String, Talento> construirMapaTalentos(
            List<Talento> talentos
    ) {

        Map<String, Talento> mapa =
                new HashMap<>();

        for (Talento talento : talentos) {

            if (!Boolean.TRUE.equals(
                    talento.getActivo()
            )) {

                continue;
            }

            String clave =
                    construirClaveTalento(
                            talento.getNombre(),
                            talento.getRol()
                    );

            mapa.put(
                    clave,
                    talento
            );
        }

        return mapa;
    }

    // =========================================================
    // CONSTRUIR MAPA DE ASIGNACIONES
    // =========================================================

    private Map<String, IniciativaTalento>
            construirMapaAsignaciones(
                    List<IniciativaTalento> asignaciones
            ) {

        Map<String, IniciativaTalento> mapa =
                new HashMap<>();

        for (IniciativaTalento asignacion : asignaciones) {

            if (asignacion.getIniciativa() == null
                    || asignacion.getTalento() == null) {

                continue;
            }

            String clave =
                    construirClaveAsignacion(
                            asignacion
                                    .getIniciativa()
                                    .getId(),
                            asignacion.getRol(),
                            asignacion
                                    .getTalento()
                                    .getId()
                    );

            mapa.put(
                    clave,
                    asignacion
            );
        }

        return mapa;
    }

    // =========================================================
    // CLAVE TALENTO
    // =========================================================

    private String construirClaveTalento(
            String nombre,
            String rol
    ) {

        return normalizar(nombre)
                + "|"
                + normalizar(rol);
    }

    // =========================================================
    // CLAVE ASIGNACIÓN
    // =========================================================

    private String construirClaveAsignacion(
            Long iniciativaId,
            String rol,
            Long talentoId
    ) {

        return iniciativaId
                + "|"
                + normalizar(rol)
                + "|"
                + talentoId;
    }

    // =========================================================
    // NORMALIZAR
    // =========================================================

    private String normalizar(
            String valor
    ) {

        if (valor == null) {
            return "";
        }

        return valor
                .trim()
                .toUpperCase();
    }
}