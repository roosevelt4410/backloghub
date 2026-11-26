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
import jakarta.persistence.Table;

@Entity
@Table(
    name = "seguimientos"
)
public class Seguimiento {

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
    // ETAPA EN LA QUE OCURRIÓ
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etapa_iniciativa_id")
    private EtapaIniciativa etapaIniciativa;

    // =========================================================
    // ESTADOS
    // =========================================================

    @Column(
        name = "estado_anterior"
    )
    private String estadoAnterior;

    @Column(
        name = "estado_nuevo",
        nullable = false
    )
    private String estadoNuevo;

    // =========================================================
    // SEGUIMIENTO
    // =========================================================

    @Column(
        name = "comentario",
        columnDefinition = "TEXT",
        nullable = false
    )
    private String comentario;

    @Column(
        name = "usuario",
        nullable = false
    )
    private String usuario;

    // =========================================================
    // AUDITORÍA
    // =========================================================

    @Column(
        name = "created_at",
        updatable = false
    )
    private LocalDateTime createdAt;

    // =========================================================
    // CICLO DE VIDA
    // =========================================================

    @PrePersist
    public void prePersist() {

        if (createdAt == null) {
            createdAt =
                LocalDateTime.now();
        }
    }

    // =========================================================
    // GETTERS Y SETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public void setId(
        Long id
    ) {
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

    public EtapaIniciativa getEtapaIniciativa() {
        return etapaIniciativa;
    }

    public void setEtapaIniciativa(
        EtapaIniciativa etapaIniciativa
    ) {
        this.etapaIniciativa =
            etapaIniciativa;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(
        String estadoAnterior
    ) {
        this.estadoAnterior =
            estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(
        String estadoNuevo
    ) {
        this.estadoNuevo =
            estadoNuevo;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(
        String comentario
    ) {
        this.comentario =
            comentario;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(
        String usuario
    ) {
        this.usuario = usuario;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(
        LocalDateTime createdAt
    ) {
        this.createdAt = createdAt;
    }
}