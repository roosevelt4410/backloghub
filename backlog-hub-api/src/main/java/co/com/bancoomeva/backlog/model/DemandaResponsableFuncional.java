
package co.com.bancoomeva.backlog.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "demanda_responsable_funcional",
    schema = "sch_qa_backloghub"
)
public class DemandaResponsableFuncional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "equipo_destino", nullable = false, length = 150)
    private String equipoDestino;

    @Column(name = "cargo_funcional", nullable = false, length = 150)
    private String cargoFuncional;

    @Column(nullable = false, length = 150)
    private String username;

    @Column(nullable = false)
    private Boolean activo = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEquipoDestino() {
        return equipoDestino;
    }

    public void setEquipoDestino(String equipoDestino) {
        this.equipoDestino = equipoDestino;
    }

    public String getCargoFuncional() {
        return cargoFuncional;
    }

    public void setCargoFuncional(String cargoFuncional) {
        this.cargoFuncional = cargoFuncional;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
