package co.com.bancoomeva.backlog.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.persistence.EntityManager;

@RestController
@RequestMapping("/api/organizacion")
public class OrganizacionUsuariosController {
    private final EntityManager em;

    public OrganizacionUsuariosController(EntityManager em) { this.em = em; }

    public record UsuarioDTO(Long id, String usuarioRed, String nombreCompleto, String correo) {}

    @GetMapping("/usuarios")
    public List<UsuarioDTO> usuarios() {
        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery("""
            SELECT id, usuario_red, nombre_completo, correo
            FROM sch_qa_backloghub.usuario_backlog
            WHERE activo = true
            ORDER BY nombre_completo
            """).getResultList();
        return rows.stream().map(r -> new UsuarioDTO(
            ((Number) r[0]).longValue(), (String) r[1], (String) r[2], (String) r[3]
        )).toList();
    }
}
