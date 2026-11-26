package co.com.bancoomeva.backlog.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;

@Entity
@Table(name = "organizacion_equipo_usuario", schema = "sch_qa_backloghub")
public class OrganizacionEquipoUsuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "equipo_id", nullable = false)
    private Long equipoId;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "rol_funcional", nullable = false)
    private String rolFuncional;
    @Column(name = "dedicacion_porcentaje", nullable = false)
    private BigDecimal dedicacionPorcentaje;
    @Column(name = "activo", nullable = false)
    private Boolean activo;
    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    public Long getId() { return id; }
    public Long getEquipoId() { return equipoId; }
    public void setEquipoId(Long value) { this.equipoId = value; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long value) { this.usuarioId = value; }
    public String getRolFuncional() { return rolFuncional; }
    public void setRolFuncional(String value) { this.rolFuncional = value; }
    public BigDecimal getDedicacionPorcentaje() { return dedicacionPorcentaje; }
    public void setDedicacionPorcentaje(BigDecimal value) { this.dedicacionPorcentaje = value; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean value) { this.activo = value; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime value) { this.fechaActualizacion = value; }
}
