package co.com.bancoomeva.backlog.dto;

import java.math.BigDecimal;

public class GestionCapacidadDTO {

    private Long talentoId;
    private String talento;
    private String rol;
    private String periodo;

    private BigDecimal capacidadInstalada;
    private BigDecimal esfuerzoAsignado;
    private BigDecimal capacidadDisponible;
    private BigDecimal porcentajeUtilizacion;

    private Integer totalIniciativas;

    public GestionCapacidadDTO() {
    }

    public Long getTalentoId() {
        return talentoId;
    }

    public void setTalentoId(Long talentoId) {
        this.talentoId = talentoId;
    }

    public String getTalento() {
        return talento;
    }

    public void setTalento(String talento) {
        this.talento = talento;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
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

    public Integer getTotalIniciativas() {
        return totalIniciativas;
    }

    public void setTotalIniciativas(
        Integer totalIniciativas
    ) {
        this.totalIniciativas = totalIniciativas;
    }
}