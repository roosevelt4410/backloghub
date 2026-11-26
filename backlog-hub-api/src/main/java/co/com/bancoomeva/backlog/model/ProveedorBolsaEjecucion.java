
package co.com.bancoomeva.backlog.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "proveedor_bolsa_ejecucion", schema = "sch_qa_backloghub")
public class ProveedorBolsaEjecucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bolsa_id", nullable = false)
    private Long bolsaId;

    @Column(name = "iniciativa_id", nullable = false)
    private Long iniciativaId;

    @Column(name = "tarifa_perfil_id")
    private Long tarifaPerfilId;

    @Column(name = "fecha_ejecucion", nullable = false)
    private LocalDate fechaEjecucion;

    @Column(name = "horas_ejecutadas", nullable = false)
    private BigDecimal horasEjecutadas;

    @Column(name = "tarifa_hora_aplicada", nullable = false)
    private BigDecimal tarifaHoraAplicada;

    @Column(
    	    name = "valor_ejecutado",
    	    insertable = false,
    	    updatable = false
    	)
    	private BigDecimal valorEjecutado;

    @Column(name = "observacion")
    private String observacion;

    @Column(name = "registrado_por", nullable = false)
    private String registradoPor;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    public void prePersist() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBolsaId() { return bolsaId; }
    public void setBolsaId(Long bolsaId) { this.bolsaId = bolsaId; }

    public Long getIniciativaId() { return iniciativaId; }
    public void setIniciativaId(Long iniciativaId) { this.iniciativaId = iniciativaId; }

    public Long getTarifaPerfilId() { return tarifaPerfilId; }
    public void setTarifaPerfilId(Long tarifaPerfilId) { this.tarifaPerfilId = tarifaPerfilId; }

    public LocalDate getFechaEjecucion() { return fechaEjecucion; }
    public void setFechaEjecucion(LocalDate fechaEjecucion) { this.fechaEjecucion = fechaEjecucion; }

    public BigDecimal getHorasEjecutadas() { return horasEjecutadas; }
    public void setHorasEjecutadas(BigDecimal horasEjecutadas) {
        this.horasEjecutadas = horasEjecutadas;
    }

    public BigDecimal getTarifaHoraAplicada() { return tarifaHoraAplicada; }
    public void setTarifaHoraAplicada(BigDecimal tarifaHoraAplicada) {
        this.tarifaHoraAplicada = tarifaHoraAplicada;
    }

    public BigDecimal getValorEjecutado() { return valorEjecutado; }
    public void setValorEjecutado(BigDecimal valorEjecutado) {
        this.valorEjecutado = valorEjecutado;
    }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public String getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(String registradoPor) { this.registradoPor = registradoPor; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
