package co.com.bancoomeva.backlog.dto;

import java.math.BigDecimal;

public class ResumenCapacidadRolDTO {

    private String periodo;
    private String rol;

    private BigDecimal capacidadInstalada;
    private BigDecimal esfuerzoAsignado;
    private BigDecimal capacidadDisponible;
    private BigDecimal porcentajeUtilizacion;

    private Integer totalPersonas;
    private Integer totalIniciativas;

    private String estadoCapacidad;

    public ResumenCapacidadRolDTO() {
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
        this.capacidadInstalada = capacidadInstalada;
    }

    public BigDecimal getEsfuerzoAsignado() {
        return esfuerzoAsignado;
    }

    public void setEsfuerzoAsignado(
        BigDecimal esfuerzoAsignado
    ) {
        this.esfuerzoAsignado = esfuerzoAsignado;
    }

    public BigDecimal getCapacidadDisponible() {
        return capacidadDisponible;
    }

    public void setCapacidadDisponible(
        BigDecimal capacidadDisponible
    ) {
        this.capacidadDisponible = capacidadDisponible;
    }

    public BigDecimal getPorcentajeUtilizacion() {
        return porcentajeUtilizacion;
    }

    public void setPorcentajeUtilizacion(
        BigDecimal porcentajeUtilizacion
    ) {
        this.porcentajeUtilizacion = porcentajeUtilizacion;
    }

    public Integer getTotalPersonas() {
        return totalPersonas;
    }

    public void setTotalPersonas(Integer totalPersonas) {
        this.totalPersonas = totalPersonas;
    }

    public Integer getTotalIniciativas() {
        return totalIniciativas;
    }

    public void setTotalIniciativas(
        Integer totalIniciativas
    ) {
        this.totalIniciativas = totalIniciativas;
    }

    public String getEstadoCapacidad() {
        return estadoCapacidad;
    }

    public void setEstadoCapacidad(
        String estadoCapacidad
    ) {
        this.estadoCapacidad = estadoCapacidad;
    }
}