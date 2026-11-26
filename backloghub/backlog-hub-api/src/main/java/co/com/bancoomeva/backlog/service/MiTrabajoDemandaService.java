
package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.dto.demanda.MiActividadDemandaResponse;
import co.com.bancoomeva.backlog.model.DemandaActividad;
import co.com.bancoomeva.backlog.model.DemandaFlujo;
import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.repository.DemandaActividadRepository;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;

@Service
public class MiTrabajoDemandaService {

    private final DemandaActividadRepository actividadRepository;
    private final IniciativaRepository iniciativaRepository;

    public MiTrabajoDemandaService(
            DemandaActividadRepository actividadRepository,
            IniciativaRepository iniciativaRepository
    ) {
        this.actividadRepository = actividadRepository;
        this.iniciativaRepository = iniciativaRepository;
    }

    // =========================================================
    // MI TRABAJO - ACTIVIDADES DEL MOTOR DE DEMANDA
    // =========================================================

    @Transactional(readOnly = true)
    public List<MiActividadDemandaResponse> consultarPendientes(
            String username
    ) {

        String usuario = validarUsuario(username);

        return actividadRepository
            .buscarMisActividadesPendientes(usuario)
            .stream()
            .map(this::construirRespuesta)
            .toList();
    }

    // =========================================================
    // MI TRABAJO - INICIATIVAS DEL BACKLOG
    // =========================================================

    /**
     * Recupera las iniciativas donde el usuario autenticado
     * aparece como ingeniero de soluciones.
     *
     * La identidad se resuelve mediante:
     *
     * usuario_backlog
     * usuario_backlog_alias
     *
     * No modifica las iniciativas ni sus estados.
     */
    @Transactional(readOnly = true)
    public List<Iniciativa> consultarMisIniciativas(
            String username
    ) {

        String usuario = validarUsuario(username);

        return iniciativaRepository
            .buscarMisIniciativasPorUsuarioRed(usuario);
    }

    // =========================================================
    // MI TRABAJO - TODAS LAS INICIATIVAS ASIGNADAS
    // =========================================================

    /**
     * Recupera las iniciativas en las que el usuario
     * autenticado participa en cualquiera de los roles
     * registrados en el Backlog.
     *
     * No concede permisos para aprobar actividades
     * del motor de demanda.
     */
    @Transactional(readOnly = true)
    public List<Iniciativa> consultarIniciativasAsignadas(
            String username
    ) {

        String usuario = validarUsuario(username);

        return iniciativaRepository
            .buscarAsignadasPorUsuarioRed(usuario);
    }

    // =========================================================
    // VALIDACION DEL USUARIO AUTENTICADO
    // =========================================================

    private String validarUsuario(String username) {

        if (username == null || username.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "No se pudo identificar al usuario autenticado"
            );
        }

        return username.trim();
    }

    // =========================================================
    // CONSTRUCCION DE RESPUESTA - ACTIVIDADES
    // =========================================================

    private MiActividadDemandaResponse construirRespuesta(
            DemandaActividad actividad
    ) {

        DemandaFlujo flujo = actividad.getFlujo();
        Iniciativa iniciativa = flujo.getIniciativa();

        return new MiActividadDemandaResponse(
            actividad.getId(),
            iniciativa.getId(),
            iniciativa.getWo(),
            iniciativa.getNombreWo(),
            iniciativa.getFrente(),
            actividad.getCodigo(),
            actividad.getNombre(),
            actividad.getEstado(),
            flujo.getEstado(),
            actividad.getResponsable(),
            actividad.getFechaCreacion()
        );
    }
}
