package co.com.bancoomeva.backlog.dto;

import java.math.BigDecimal;

public class DemandaCapacidadRolDTO {

    private String periodo;
    private String rol;

    private BigDecimal capacidadInstalada;
    private BigDecimal demandaHoras;
    private BigDecimal brechaHoras;

    private BigDecimal porcentajeUtilizacion;
    private BigDecimal porcentajeCobertura;

    private Integer totalPersonas;
    private Integer totalIniciativas;

    private String estadoCapacidad;

    public DemandaCapacidadRolDTO() {
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public BigDecimal getCapacidadInstalada() {
        return capacidadInstalada;
    }

    public void setCapacidadInstalada(
        BigDecimal capacidadInstalada
    ) {
        this.capacidadInstalada =
            capacidadInstalada;
    }

    public BigDecimal getDemandaHoras() {
        return demandaHoras;
    }

    public void setDemandaHoras(
        BigDecimal demandaHoras
    ) {
        this.demandaHoras =
            demandaHoras;
    }

    public BigDecimal getBrechaHoras() {
        return brechaHoras;
    }

    public void setBrechaHoras(
        BigDecimal brechaHoras
    ) {
        this.brechaHoras =
            brechaHoras;
    }

    public BigDecimal getPorcentajeUtilizacion() {
        return porcentajeUtilizacion;
    }

    public void setPorcentajeUtilizacion(
        BigDecimal porcentajeUtilizacion
    ) {
        this.porcentajeUtilizacion =
            porcentajeUtilizacion;
    }

    public BigDecimal getPorcentajeCobertura() {
        return porcentajeCobertura;
    }

    public void setPorcentajeCobertura(
        BigDecimal porcentajeCobertura
    ) {
        this.porcentajeCobertura =
            porcentajeCobertura;
    }

    public Integer getTotalPersonas() {
        return totalPersonas;
    }

    public void setTotalPersonas(
        Integer totalPersonas
    ) {
        this.totalPersonas =
            totalPersonas;
    }

    public Integer getTotalIniciativas() {
        return totalIniciativas;
    }

    public void setTotalIniciativas(
        Integer totalIniciativas
    ) {
        this.totalIniciativas =
            totalIniciativas;
    }

    public String getEstadoCapacidad() {
        return estadoCapacidad;
    }

    public void setEstadoCapacidad(
        String estadoCapacidad
    ) {
        this.estadoCapacidad =
            estadoCapacidad;
    }
}