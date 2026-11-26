
package co.com.bancoomeva.backlog.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "demanda_actividad_config",
    schema = "sch_qa_backloghub"
)
public class DemandaActividadConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(name = "fase")
    private Integer fase;

    @Column(name = "responsable_funcional", nullable = false)
    private String responsableFuncional;

    @Column(name = "tipo_registro", nullable = false)
    private String tipoRegistro;

    @Column(name = "horas_sugeridas")
    private BigDecimal horasSugeridas;

    @Column(name = "ans_dias_habiles")
    private Integer ansDiasHabiles;

    @Column(name = "predecesora")
    private String predecesora;

    @Column(name = "seccion_wo")
    private String seccionWo;

    @Column(name = "obligatoria")
    private Boolean obligatoria;

    @Column(name = "activo")
    private Boolean activo;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public Integer getFase() {
        return fase;
    }

    public String getResponsableFuncional() {
        return responsableFuncional;
    }

    public String getTipoRegistro() {
        return tipoRegistro;
    }

    public BigDecimal getHorasSugeridas() {
        return horasSugeridas;
    }

    public Integer getAnsDiasHabiles() {
        return ansDiasHabiles;
    }

    public String getPredecesora() {
        return predecesora;
    }

    public String getSeccionWo() {
        return seccionWo;
    }

    public Boolean getObligatoria() {
        return obligatoria;
    }

    public Boolean getActivo() {
        return activo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
