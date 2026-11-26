package co.com.bancoomeva.backlog.dto;

import java.time.LocalDateTime;

public class EtapaIniciativaResponse {

    private Long id;

    private Long iniciativaId;

    private String estado;

    private String responsable;

    private LocalDateTime fechaInicio;

    private LocalDateTime fechaObjetivo;

    private LocalDateTime fechaCierre;

    private Integer diasPlanificados;

    private Long diasRestantes;

    private Long diasRetraso;

    private String estadoCumplimiento;

    private Boolean activa;

    // =========================================================
    // GETTERS Y SETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public void setId(
        Long id
    ) {
        this.id = id;
    }

    public Long getIniciativaId() {
        return iniciativaId;
    }

    public void setIniciativaId(
        Long iniciativaId
    ) {
        this.iniciativaId =
            iniciativaId;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(
        String estado
    ) {
        this.estado = estado;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(
        String responsable
    ) {
        this.responsable =
            responsable;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(
        LocalDateTime fechaInicio
    ) {
        this.fechaInicio =
            fechaInicio;
    }

    public LocalDateTime getFechaObjetivo() {
        return fechaObjetivo;
    }

    public void setFechaObjetivo(
        LocalDateTime fechaObjetivo
    ) {
        this.fechaObjetivo =
            fechaObjetivo;
    }

    public LocalDateTime getFechaCierre() {
        return fechaCierre;
    }

    public void setFechaCierre(
        LocalDateTime fechaCierre
    ) {
        this.fechaCierre =
            fechaCierre;
    }

    public Integer getDiasPlanificados() {
        return diasPlanificados;
    }

    public void setDiasPlanificados(
        Integer diasPlanificados
    ) {
        this.diasPlanificados =
            diasPlanificados;
    }

    public Long getDiasRestantes() {
        return diasRestantes;
    }

    public void setDiasRestantes(
        Long diasRestantes
    ) {
        this.diasRestantes =
            diasRestantes;
    }

    public Long getDiasRetraso() {
        return diasRetraso;
    }

    public void setDiasRetraso(
        Long diasRetraso
    ) {
        this.diasRetraso =
            diasRetraso;
    }

    public String getEstadoCumplimiento() {
        return estadoCumplimiento;
    }

    public void setEstadoCumplimiento(
        String estadoCumplimiento
    ) {
        this.estadoCumplimiento =
            estadoCumplimiento;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(
        Boolean activa
    ) {
        this.activa = activa;
    }
}