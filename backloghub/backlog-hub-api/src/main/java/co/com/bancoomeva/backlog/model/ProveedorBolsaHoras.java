
package co.com.bancoomeva.backlog.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "proveedor_bolsa_horas", schema = "sch_qa_backloghub")
public class ProveedorBolsaHoras {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "proveedor_id", nullable = false)
    private Long proveedorId;

    @Column(name = "servicio_catalogo_valor_id", nullable = false)
    private Long servicioCatalogoValorId;

    @Column(name = "direccion_id", nullable = false)
    private Long direccionId;

    @Column(name = "equipo_id")
    private Long equipoId;

    @Column(name = "numero_contrato")
    private String numeroContrato;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "horas_contratadas", nullable = false)
    private BigDecimal horasContratadas;

    @Column(name = "horas_ejecutadas_iniciales", nullable = false)
    private BigDecimal horasEjecutadasIniciales = BigDecimal.ZERO;

    @Column(name = "tipo_tarifa", nullable = false)
    private String tipoTarifa;

    @Column(name = "tarifa_hora")
    private BigDecimal tarifaHora;

    @Column(nullable = false)
    private Boolean activa = true;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    public void prePersist() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProveedorId() { return proveedorId; }
    public void setProveedorId(Long proveedorId) { this.proveedorId = proveedorId; }

    public Long getServicioCatalogoValorId() { return servicioCatalogoValorId; }
    public void setServicioCatalogoValorId(Long servicioCatalogoValorId) {
        this.servicioCatalogoValorId = servicioCatalogoValorId;
    }

    public Long getDireccionId() { return direccionId; }
    public void setDireccionId(Long direccionId) { this.direccionId = direccionId; }

    public Long getEquipoId() { return equipoId; }
    public void setEquipoId(Long equipoId) { this.equipoId = equipoId; }

    public String getNumeroContrato() { return numeroContrato; }
    public void setNumeroContrato(String numeroContrato) { this.numeroContrato = numeroContrato; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public BigDecimal getHorasContratadas() { return horasContratadas; }
    public void setHorasContratadas(BigDecimal horasContratadas) {
        this.horasContratadas = horasContratadas;
    }

    public BigDecimal getHorasEjecutadasIniciales() { return horasEjecutadasIniciales; }
    public void setHorasEjecutadasIniciales(BigDecimal horasEjecutadasIniciales) {
        this.horasEjecutadasIniciales = horasEjecutadasIniciales;
    }

    public String getTipoTarifa() { return tipoTarifa; }
    public void setTipoTarifa(String tipoTarifa) { this.tipoTarifa = tipoTarifa; }

    public BigDecimal getTarifaHora() { return tarifaHora; }
    public void setTarifaHora(BigDecimal tarifaHora) { this.tarifaHora = tarifaHora; }

    public Boolean getActiva() { return activa; }
    public void setActiva(Boolean activa) { this.activa = activa; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
