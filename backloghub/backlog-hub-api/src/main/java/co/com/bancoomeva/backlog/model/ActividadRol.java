package co.com.bancoomeva.backlog.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "actividad_rol"
)
public class ActividadRol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String rol;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(name = "horas_estimadas", nullable = false)
    private Integer horasEstimadas;

    @Column(nullable = false)
    private Boolean activo = true;

    public ActividadRol() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getHorasEstimadas() {
        return horasEstimadas;
    }

    public void setHorasEstimadas(Integer horasEstimadas) {
        this.horasEstimadas = horasEstimadas;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}