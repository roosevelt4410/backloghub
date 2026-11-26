
package co.com.bancoomeva.backlog.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "demanda_solicitud_detalle",
    schema = "sch_qa_backloghub"
)
public class DemandaSolicitudDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "iniciativa_id",
        nullable = false,
        unique = true
    )
    private Iniciativa iniciativa;

    // Equipo que recibe la solicitud.
    // Es independiente del frente de negocio.
    @Column(name = "equipo_destino", length = 150)
    private String equipoDestino;

    @Column(name = "product_owner", length = 150)
    private String productOwner;

    @Column(name = "centro_costos", length = 100)
    private String centroCostos;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        name = "areas_intervienen",
        columnDefinition = "jsonb"
    )
    private List<String> areasIntervienen = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        name = "criterios_aceptacion",
        columnDefinition = "jsonb"
    )
    private List<CriterioAceptacion> criteriosAceptacion =
            new ArrayList<>();

    @Column(
        name = "criterios_tecnicos",
        columnDefinition = "TEXT"
    )
    private String criteriosTecnicos;

    @Column(
        name = "url_prototipo",
        columnDefinition = "TEXT"
    )
    private String urlPrototipo;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @PrePersist
    public void prePersist() {
        LocalDateTime ahora = LocalDateTime.now();

        if (fechaCreacion == null) {
            fechaCreacion = ahora;
        }

        fechaActualizacion = ahora;
    }

    @PreUpdate
    public void preUpdate() {
        fechaActualizacion = LocalDateTime.now();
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

    public String getEquipoDestino() {
        return equipoDestino;
    }

    public void setEquipoDestino(String equipoDestino) {
        this.equipoDestino = equipoDestino;
    }

    public String getProductOwner() {
        return productOwner;
    }

    public void setProductOwner(String productOwner) {
        this.productOwner = productOwner;
    }

    public String getCentroCostos() {
        return centroCostos;
    }

    public void setCentroCostos(String centroCostos) {
        this.centroCostos = centroCostos;
    }

    public List<String> getAreasIntervienen() {
        return areasIntervienen;
    }

    public void setAreasIntervienen(List<String> areasIntervienen) {
        this.areasIntervienen = areasIntervienen;
    }

    public List<CriterioAceptacion> getCriteriosAceptacion() {
        return criteriosAceptacion;
    }

    public void setCriteriosAceptacion(
            List<CriterioAceptacion> criteriosAceptacion) {
        this.criteriosAceptacion = criteriosAceptacion;
    }

    public String getCriteriosTecnicos() {
        return criteriosTecnicos;
    }

    public void setCriteriosTecnicos(String criteriosTecnicos) {
        this.criteriosTecnicos = criteriosTecnicos;
    }

    public String getUrlPrototipo() {
        return urlPrototipo;
    }

    public void setUrlPrototipo(String urlPrototipo) {
        this.urlPrototipo = urlPrototipo;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(
            LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public static class CriterioAceptacion {

        private String dado;
        private String cuando;
        private String entonces;

        public CriterioAceptacion() {
        }

        public CriterioAceptacion(
                String dado,
                String cuando,
                String entonces) {
            this.dado = dado;
            this.cuando = cuando;
            this.entonces = entonces;
        }

        public String getDado() {
            return dado;
        }

        public void setDado(String dado) {
            this.dado = dado;
        }

        public String getCuando() {
            return cuando;
        }

        public void setCuando(String cuando) {
            this.cuando = cuando;
        }

        public String getEntonces() {
            return entonces;
        }

        public void setEntonces(String entonces) {
            this.entonces = entonces;
        }
    }
}
