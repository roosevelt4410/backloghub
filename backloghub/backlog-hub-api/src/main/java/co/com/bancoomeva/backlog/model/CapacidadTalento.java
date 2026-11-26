package co.com.bancoomeva.backlog.model;

import java.math.BigDecimal;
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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "capacidades_talento",
    		
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_capacidad_talento_periodo",
            columnNames = {
                "talento_id",
                "periodo"
            }
        )
    }
)
public class CapacidadTalento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // TALENTO
    // =========================================================

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(
        name = "talento_id",
        nullable = false
    )
    private Talento talento;

    // =========================================================
    // PERIODO / SPRINT
    // =========================================================

    /*
     * Por ahora podemos manejar:
     *
     * SP0
     * SP1
     * SP2
     * SP3
     * SP4
     * SP5
     *
     * Más adelante este campo puede convertirse
     * en una relación con una entidad Sprint.
     */
    @Column(
        name = "periodo",
        nullable = false,
        length = 50
    )
    private String periodo;

    // =========================================================
    // CAPACIDAD
    // =========================================================

    /*
     * Capacidad disponible declarada para el talento
     * durante el periodo.
     *
     * No representa automáticamente 8h x días.
     * Debe provenir de la regla definida por negocio.
     */
    @Column(
        name = "horas_disponibles",
        nullable = false,
        precision = 10,
        scale = 2
    )
    private BigDecimal horasDisponibles;

    // =========================================================
    // OBSERVACIÓN
    // =========================================================

    @Column(
        name = "observacion",
        length = 1000
    )
    private String observacion;

    // =========================================================
    // AUDITORÍA
    // =========================================================

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(
        name = "updated_at",
        nullable = false
    )
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {

        LocalDateTime ahora =
            LocalDateTime.now();

        this.createdAt = ahora;
        this.updatedAt = ahora;
    }

    @PreUpdate
    public void preUpdate() {

        this.updatedAt =
            LocalDateTime.now();
    }

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public CapacidadTalento() {
    }

    // =========================================================
    // GETTERS / SETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Talento getTalento() {
        return talento;
    }

    public void setTalento(
        Talento talento
    ) {
        this.talento = talento;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(
        String periodo
    ) {
        this.periodo = periodo;
    }

    public BigDecimal getHorasDisponibles() {
        return horasDisponibles;
    }

    public void setHorasDisponibles(
        BigDecimal horasDisponibles
    ) {
        this.horasDisponibles =
            horasDisponibles;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(
        String observacion
    ) {
        this.observacion = observacion;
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