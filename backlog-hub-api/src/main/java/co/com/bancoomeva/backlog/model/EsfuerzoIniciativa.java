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
    name = "esfuerzos_iniciativa",
    		
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_esfuerzo_iniciativa_talento_rol",
            columnNames = {
                "iniciativa_id",
                "talento_id",
                "rol"
            }
        )
    }
)
public class EsfuerzoIniciativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // INICIATIVA
    // =========================================================

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(
        name = "iniciativa_id",
        nullable = false
    )
    private Iniciativa iniciativa;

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
    // ROL DENTRO DE LA INICIATIVA
    // =========================================================

    /*
     * Ejemplos:
     *
     * EXPERTO_FUNCIONAL
     * EXPERTO_TECNICO
     * INGENIERO_SOLUCIONES
     * INGENIERO_RQM
     *
     * El rol se guarda aquí porque una persona podría
     * participar con diferentes responsabilidades.
     */
    @Column(
        name = "rol",
        nullable = false,
        length = 100
    )
    private String rol;

    // =========================================================
    // ESFUERZO
    // =========================================================

    /*
     * Esfuerzo estimado que ESTE talento consume
     * específicamente dentro de ESTA iniciativa.
     */
    @Column(
        name = "horas_estimadas",
        nullable = false,
        precision = 10,
        scale = 2
    )
    private BigDecimal horasEstimadas;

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

    public EsfuerzoIniciativa() {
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

    public Iniciativa getIniciativa() {
        return iniciativa;
    }

    public void setIniciativa(
        Iniciativa iniciativa
    ) {
        this.iniciativa = iniciativa;
    }

    public Talento getTalento() {
        return talento;
    }

    public void setTalento(
        Talento talento
    ) {
        this.talento = talento;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(
        String rol
    ) {
        this.rol = rol;
    }

    public BigDecimal getHorasEstimadas() {
        return horasEstimadas;
    }

    public void setHorasEstimadas(
        BigDecimal horasEstimadas
    ) {
        this.horasEstimadas =
            horasEstimadas;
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