package co.com.bancoomeva.backlog.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "etapas_iniciativa"
)
public class EtapaIniciativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // INICIATIVA
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "iniciativa_id",
        nullable = false
    )
    private Iniciativa iniciativa;

    // =========================================================
    // ETAPA
    // =========================================================

    @Column(nullable = false)
    private String estado;

    @Column(name = "responsable")
    private String responsable;

    // =========================================================
    // PLANIFICACIÓN
    // =========================================================

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_objetivo")
    private LocalDateTime fechaObjetivo;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @Column(name = "dias_planificados")
    private Integer diasPlanificados;

    // =========================================================
    // CONTROL
    // =========================================================

    @Column(name = "estado_cumplimiento")
    private String estadoCumplimiento;

    @Column(name = "activa", nullable = false)
    private Boolean activa;

    // =========================================================
    // AUDITORÍA
    // =========================================================

    @Column(
        name = "created_at",
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // =========================================================
    // CICLO DE VIDA
    // =========================================================

    @PrePersist
    public void prePersist() {

        LocalDateTime ahora =
            LocalDateTime.now();

        if (fechaInicio == null) {
            fechaInicio = ahora;
        }

        if (activa == null) {
            activa = true;
        }

        if (estadoCumplimiento == null) {
            estadoCumplimiento = "EN_TIEMPO";
        }

        createdAt = ahora;
        updatedAt = ahora;
    }

    @PreUpdate
    public void preUpdate() {

        updatedAt =
            LocalDateTime.now();
    }

    // =========================================================
    // GETTERS Y SETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Iniciativa getIniciativa() {
        return iniciativa;
    }

    public void setIniciativa(
        Iniciativa iniciativa
    ) {
        this.iniciativa = iniciativa;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(
        String estado
    ) {
        this.estado = estado;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(
        String responsable
    ) {
        this.responsable = responsable;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(
        LocalDateTime fechaInicio
    ) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDateTime getFechaObjetivo() {
        return fechaObjetivo;
    }

    public void setFechaObjetivo(
        LocalDateTime fechaObjetivo
    ) {
        this.fechaObjetivo = fechaObjetivo;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(
        LocalDateTime fechaCierre
    ) {
        this.fechaCierre = fechaCierre;
    }

    public Integer getDiasPlanificados() {
        return diasPlanificados;
    }

    public void setDiasPlanificados(
        Integer diasPlanificados
    ) {
        this.diasPlanificados =
            diasPlanificados;
    }

    public String getEstadoCumplimiento() {
        return estadoCumplimiento;
    }

    public void setEstadoCumplimiento(
        String estadoCumplimiento
    ) {
        this.estadoCumplimiento =
            estadoCumplimiento;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(
        Boolean activa
    ) {
        this.activa = activa;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(
        LocalDateTime createdAt
    ) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(
        LocalDateTime updatedAt
    ) {
        this.updatedAt = updatedAt;
    }
}