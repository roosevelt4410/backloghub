package co.com.bancoomeva.backlog.model;

import java.math.BigDecimal;

import jakarta.persistence.*;

@Entity
@Table(name = "actividad_iniciativa")
public class ActividadIniciativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(
        name = "iniciativa_id",
        nullable = false
    )
    private Iniciativa iniciativa;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(
        name = "talento_id",
        nullable = false
    )
    private Talento talento;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(
        name = "actividad_rol_id",
        nullable = false
    )
    private ActividadRol actividadRol;

    @Column(
        name = "horas_estimadas",
        nullable = false,
        precision = 10,
        scale = 2
    )
    private BigDecimal horasEstimadas;

    @Column(
        name = "horas_reales",
        precision = 10,
        scale = 2
    )
    private BigDecimal horasReales;

    @Column(
        nullable = false,
        length = 30
    )
    private String estado = "PENDIENTE";

    @Column(length = 500)
    private String observacion;

    public ActividadIniciativa() {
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

    public void setIniciativa(Iniciativa iniciativa) {
        this.iniciativa = iniciativa;
    }

    public Talento getTalento() {
        return talento;
    }

    public void setTalento(Talento talento) {
        this.talento = talento;
    }

    public ActividadRol getActividadRol() {
        return actividadRol;
    }

    public void setActividadRol(
        ActividadRol actividadRol
    ) {
        this.actividadRol = actividadRol;
    }

    public BigDecimal getHorasEstimadas() {
        return horasEstimadas;
    }

    public void setHorasEstimadas(
        BigDecimal horasEstimadas
    ) {
        this.horasEstimadas = horasEstimadas;
    }

    public BigDecimal getHorasReales() {
        return horasReales;
    }

    public void setHorasReales(
        BigDecimal horasReales
    ) {
        this.horasReales = horasReales;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}