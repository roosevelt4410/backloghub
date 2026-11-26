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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "iniciativa_talento",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_iniciativa_talento_rol",
            columnNames = {
                "iniciativa_id",
                "talento_id",
                "rol"
            }
        )
    }
)
public class IniciativaTalento {

    @Id
    @GeneratedValue(
        strategy = GenerationType.IDENTITY
    )
    private Long id;

    @ManyToOne(
        fetch = FetchType.EAGER,
        optional = false
    )
    @JoinColumn(
        name = "iniciativa_id",
        nullable = false
    )
    private Iniciativa iniciativa;

    @ManyToOne(
        fetch = FetchType.EAGER,
        optional = false
    )
    @JoinColumn(
        name = "talento_id",
        nullable = false
    )
    private Talento talento;

    @Column(
        name = "rol",
        nullable = false,
        length = 60
    )
    private String rol;

    @Column(
        name = "activo",
        nullable = false
    )
    private Boolean activo = true;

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

    public IniciativaTalento() {
    }

    @PrePersist
    public void prePersist() {

        LocalDateTime ahora =
            LocalDateTime.now();

        createdAt = ahora;
        updatedAt = ahora;

        if (activo == null) {
            activo = true;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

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

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(
        Boolean activo
    ) {
        this.activo = activo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}