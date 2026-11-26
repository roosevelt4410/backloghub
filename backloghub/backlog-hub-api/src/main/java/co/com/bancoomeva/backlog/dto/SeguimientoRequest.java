package co.com.bancoomeva.backlog.dto;

public class SeguimientoRequest {

    private String comentario;

    private String estadoNuevo;

    private Integer diasPlanificados;

    private String responsable;

    // =========================================================
    // GETTERS Y SETTERS
    // =========================================================

    public String getComentario() {
        return comentario;
    }

    public void setComentario(
        String comentario
    ) {
        this.comentario = comentario;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(
        String estadoNuevo
    ) {
        this.estadoNuevo = estadoNuevo;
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

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(
        String responsable
    ) {
        this.responsable = responsable;
    }
}