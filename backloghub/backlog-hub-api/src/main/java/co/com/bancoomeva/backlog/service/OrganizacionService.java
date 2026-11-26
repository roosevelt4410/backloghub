package co.com.bancoomeva.backlog.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import co.com.bancoomeva.backlog.dto.organizacion.OrganizacionRequests;
import co.com.bancoomeva.backlog.model.*;
import co.com.bancoomeva.backlog.repository.*;
import jakarta.persistence.EntityManager;

@Service
public class OrganizacionService {
    private final OrganizacionDireccionRepository direcciones;
    private final OrganizacionEquipoRepository equipos;
    private final OrganizacionEquipoUsuarioRepository integrantes;
    private final EntityManager em;

    public OrganizacionService(OrganizacionDireccionRepository direcciones,
                               OrganizacionEquipoRepository equipos,
                               OrganizacionEquipoUsuarioRepository integrantes,
                               EntityManager em) {
        this.direcciones = direcciones;
        this.equipos = equipos;
        this.integrantes = integrantes;
        this.em = em;
    }

    public List<OrganizacionDireccion> listarDirecciones() {
        return direcciones.findAllByOrderByNombreAsc();
    }
    public List<OrganizacionEquipo> listarEquipos(Long direccionId) {
        return direccionId == null ? equipos.findAll() : equipos.findByDireccionIdOrderByNombreAsc(direccionId);
    }
    public List<OrganizacionEquipoUsuario> listarIntegrantes(Long equipoId) {
        return integrantes.findByEquipoIdOrderByIdAsc(equipoId);
    }

    @Transactional
    public OrganizacionDireccion guardarDireccion(Long id, OrganizacionRequests.Direccion request) {
        OrganizacionDireccion d = id == null ? new OrganizacionDireccion() : direcciones.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dirección inexistente"));
        d.setCodigo(request.codigo().trim());
        d.setNombre(request.nombre().trim());
        d.setActivo(request.activo());
        d.setFechaActualizacion(LocalDateTime.now());
        return direcciones.save(d);
    }

    @Transactional
    public OrganizacionEquipo guardarEquipo(Long id, OrganizacionRequests.Equipo request) {
        direcciones.findById(request.direccionId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dirección inexistente"));
        OrganizacionEquipo e = id == null ? new OrganizacionEquipo() : equipos.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo inexistente"));
        e.setDireccionId(request.direccionId());
        e.setCodigo(request.codigo().trim());
        e.setNombre(request.nombre().trim());
        e.setActivo(request.activo());
        e.setFechaActualizacion(LocalDateTime.now());
        return equipos.save(e);
    }

    @Transactional
    public OrganizacionEquipoUsuario guardarIntegrante(Long id, OrganizacionRequests.Integrante request) {
        equipos.findById(request.equipoId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Equipo inexistente"));
        // Comprobación de usuario real, sin duplicar la entidad usuario_backlog.
        Number count = (Number) em.createNativeQuery(
            "SELECT COUNT(*) FROM sch_qa_backloghub.usuario_backlog WHERE id = :id AND activo = true")
            .setParameter("id", request.usuarioId()).getSingleResult();
        if (count.longValue() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Usuario corporativo inexistente o inactivo");
        }
        OrganizacionEquipoUsuario u = id == null ? new OrganizacionEquipoUsuario() : integrantes.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asignación inexistente"));
        u.setEquipoId(request.equipoId());
        u.setUsuarioId(request.usuarioId());
        u.setRolFuncional(request.rolFuncional().trim());
        u.setDedicacionPorcentaje(request.dedicacionPorcentaje());
        u.setActivo(request.activo());
        u.setFechaActualizacion(LocalDateTime.now());
        return integrantes.save(u);
    }
}
