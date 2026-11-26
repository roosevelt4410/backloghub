package co.com.bancoomeva.backlog.dto;

import java.math.BigDecimal;

public class MetricaTamanoDTO {

    private String tamano;
    private Integer cantidad;
    private BigDecimal horas;
    private BigDecimal porcentajeIniciativas;
    private BigDecimal porcentajeHoras;

    public MetricaTamanoDTO() {
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getHoras() {
        return horas;
    }

    public void setHoras(BigDecimal horas) {
        this.horas = horas;
    }

    public BigDecimal getPorcentajeIniciativas() {
        return porcentajeIniciativas;
    }

    public void setPorcentajeIniciativas(
        BigDecimal porcentajeIniciativas
    ) {
        this.porcentajeIniciativas =
            porcentajeIniciativas;
    }

    public BigDecimal getPorcentajeHoras() {
        return porcentajeHoras;
    }

    public void setPorcentajeHoras(
        BigDecimal porcentajeHoras
    ) {
        this.porcentajeHoras =
            porcentajeHoras;
    }
}