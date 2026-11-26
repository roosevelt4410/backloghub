package co.com.bancoomeva.backlog.dto;

import java.time.LocalDateTime;

public class SeguimientoResponse {

    private Long id;

    private Long iniciativaId;

    private Long etapaIniciativaId;

    private String estadoAnterior;

    private String estadoNuevo;

    private String comentario;

    private String usuario;

    private LocalDateTime createdAt;

    // =========================================================
    // CONSTRUCTOR VACÍO
    // =========================================================

    public SeguimientoResponse() {
    }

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

    public Long getEtapaIniciativaId() {
        return etapaIniciativaId;
    }

    public void setEtapaIniciativaId(
        Long etapaIniciativaId
    ) {
        this.etapaIniciativaId =
            etapaIniciativaId;
    }

    public String getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(
        String estadoAnterior
    ) {
        this.estadoAnterior =
            estadoAnterior;
    }

    public String getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(
        String estadoNuevo
    ) {
        this.estadoNuevo =
            estadoNuevo;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(
        String comentario
    ) {
        this.comentario =
            comentario;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(
        String usuario
    ) {
        this.usuario = usuario;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(
        LocalDateTime createdAt
    ) {
        this.createdAt =
            createdAt;
    }
}