
package co.com.bancoomeva.backlog.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "demanda_actividad_dependencia",
    schema = "sch_qa_backloghub",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_demanda_actividad_dependencia",
            columnNames = {
                "actividad_codigo",
                "predecesora_codigo"
            }
        )
    }
)
public class DemandaActividadDependencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "actividad_codigo",
        nullable = false,
        length = 20
    )
    private String actividadCodigo;

    @Column(
        name = "predecesora_codigo",
        nullable = false,
        length = 20
    )
    private String predecesoraCodigo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "actividad_codigo",
        referencedColumnName = "codigo",
        insertable = false,
        updatable = false
    )
    private DemandaActividadConfig actividadConfig;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "predecesora_codigo",
        referencedColumnName = "codigo",
        insertable = false,
        updatable = false
    )
    private DemandaActividadConfig predecesoraConfig;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getActividadCodigo() {
        return actividadCodigo;
    }

    public void setActividadCodigo(String actividadCodigo) {
        this.actividadCodigo = actividadCodigo;
    }

    public String getPredecesoraCodigo() {
        return predecesoraCodigo;
    }

    public void setPredecesoraCodigo(String predecesoraCodigo) {
        this.predecesoraCodigo = predecesoraCodigo;
    }

    public DemandaActividadConfig getActividadConfig() {
        return actividadConfig;
    }

    public DemandaActividadConfig getPredecesoraConfig() {
        return predecesoraConfig;
    }
}
