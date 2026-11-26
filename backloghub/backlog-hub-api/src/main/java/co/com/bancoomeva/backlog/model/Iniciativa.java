package co.com.bancoomeva.backlog.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "iniciativas")
public class Iniciativa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // IDENTIFICACIÓN INTERNA
    // =========================================================

    @Column(unique = true)
    private Integer numero;

    // =========================================================
    // ESTRUCTURA OFICIAL DEL BACKLOG
    // =========================================================

    // 1. Frente
    private String frente;

    // 2. Clasificación
    private String clasificacion;

    // 3. Épica / Padre
    @Column(name = "epica_padre")
    private String epicaPadre;
    
    @Column(name = "epica_id")
    private Long epicaId;

    // 4. Proceso
    private String proceso;

    // 5. Área solicitante
    @Column(name = "area_solicitante")
    private String areaSolicitante;

    // 6. Fecha solicitud
    @Column(name = "fecha_solicitud")
    private LocalDate fechaSolicitud;

    // 7. Usuario solicitante
    @Column(name = "usuario_solicitante")
    private String usuarioSolicitante;

    // 8. Aplicativo
    private String aplicativo;

    // 9. WO
    private String wo;

    // 10. Nombre WO
    @Column(name = "nombre_wo")
    private String nombreWo;

    // 11. Descripción WO
    @Column(name = "descripcion_wo", columnDefinition = "TEXT")
    private String descripcionWo;

    // 12. Tamaño: S / M / L
    private String tamano;

    // 13. Estado
    private String estado;

    // 14. Tiempo estimado total en horas
    @Column(name = "tiempo_estimado")
    private BigDecimal tiempoEstimado;

    // 15. Prioridad Backlog
    @Column(name = "prioridad_backlog")
    private Integer prioridadBacklog;

    // 16. Sprint
    private String sprint;

    // 17. Project Lead
    @Column(name = "project_lead")
    private String projectLead;

    // 18. Experto Técnico
    @Column(name = "experto_tecnico")
    private String expertoTecnico;

    // 19. Ingeniero Soluciones
    @Column(name = "ingeniero_soluciones")
    private String ingenieroSoluciones;

    // 20. Ingeniero de Requerimientos
    @Column(name = "ingeniero_requerimientos")
    private String ingenieroRequerimientos;

    // 21. Aliado Desarrollo
    @Column(name = "aliado_desarrollo")
    private String aliadoDesarrollo;

    // 22. Aliado Calidad
    @Column(name = "aliado_calidad")
    private String aliadoCalidad;

    // =========================================================
    // CAMPOS ACTUALES / COMPATIBILIDAD
    // =========================================================
    //
    // NO los eliminamos todavía.
    // Hay información, DataLoaders y frontend que pueden depender
    // de ellos. Los iremos migrando después.
    // =========================================================

    private String tipo;

    private String tema;

    @Column(name = "orden_trabajo")
    private String ordenTrabajo;

    @Column(name = "prioridad_negocio")
    private Integer prioridadNegocio;

    @Column(name = "area_impacto")
    private String areaImpacto;

    @Column(name = "resumen_necesidad", columnDefinition = "TEXT")
    private String resumenNecesidad;

    @Column(name = "experto_funcional")
    private String expertoFuncional;

    @Column(name = "ingeniero_rqm")
    private String ingenieroRqm;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "prioridad_tecnica")
    private String prioridadTecnica;

    private String aliado;

    @Column(name = "casa_qa")
    private String casaQa;

    @Column(name = "costo_desarrollo")
    private BigDecimal costoDesarrollo;

    @Column(name = "costo_pruebas")
    private BigDecimal costoPruebas;

    // =========================================================
    // AUDITORÍA
    // =========================================================

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // =========================================================
    // CICLO DE VIDA
    // =========================================================

    @PrePersist
    public void prePersist() {
        LocalDateTime ahora = LocalDateTime.now();

        this.createdAt = ahora;
        this.updatedAt = ahora;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // =========================================================
    // GETTERS Y SETTERS
    // =========================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public String getFrente() {
        return frente;
    }

    public void setFrente(String frente) {
        this.frente = frente;
    }

    public String getClasificacion() {
        return clasificacion;
    }

    public void setClasificacion(String clasificacion) {
        this.clasificacion = clasificacion;
    }

    public String getEpicaPadre() {
        return epicaPadre;
    }

    public void setEpicaPadre(String epicaPadre) {
        this.epicaPadre = epicaPadre;
    }

    public String getProceso() {
        return proceso;
    }

    
    public Long getEpicaId() {
        return epicaId;
    }

    public void setEpicaId(Long epicaId) {
        this.epicaId = epicaId;
    }
    public void setProceso(String proceso) {
        this.proceso = proceso;
    }

    public String getAreaSolicitante() {
        return areaSolicitante;
    }

    public void setAreaSolicitante(String areaSolicitante) {
        this.areaSolicitante = areaSolicitante;
    }

    public LocalDate getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(LocalDate fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getUsuarioSolicitante() {
        return usuarioSolicitante;
    }

    public void setUsuarioSolicitante(String usuarioSolicitante) {
        this.usuarioSolicitante = usuarioSolicitante;
    }

    public String getAplicativo() {
        return aplicativo;
    }

    public void setAplicativo(String aplicativo) {
        this.aplicativo = aplicativo;
    }

    public String getWo() {
        return wo;
    }

    public void setWo(String wo) {
        this.wo = wo;
    }

    public String getNombreWo() {
        return nombreWo;
    }

    public void setNombreWo(String nombreWo) {
        this.nombreWo = nombreWo;
    }

    public String getDescripcionWo() {
        return descripcionWo;
    }

    public void setDescripcionWo(String descripcionWo) {
        this.descripcionWo = descripcionWo;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getTiempoEstimado() {
        return tiempoEstimado;
    }

    public void setTiempoEstimado(BigDecimal tiempoEstimado) {
        this.tiempoEstimado = tiempoEstimado;
    }

    public Integer getPrioridadBacklog() {
        return prioridadBacklog;
    }

    public void setPrioridadBacklog(Integer prioridadBacklog) {
        this.prioridadBacklog = prioridadBacklog;
    }

    public String getSprint() {
        return sprint;
    }

    public void setSprint(String sprint) {
        this.sprint = sprint;
    }

    public String getProjectLead() {
        return projectLead;
    }

    public void setProjectLead(String projectLead) {
        this.projectLead = projectLead;
    }

    public String getExpertoTecnico() {
        return expertoTecnico;
    }

    public void setExpertoTecnico(String expertoTecnico) {
        this.expertoTecnico = expertoTecnico;
    }

    public String getIngenieroSoluciones() {
        return ingenieroSoluciones;
    }

    public void setIngenieroSoluciones(String ingenieroSoluciones) {
        this.ingenieroSoluciones = ingenieroSoluciones;
    }

    public String getIngenieroRequerimientos() {
        return ingenieroRequerimientos;
    }

    public void setIngenieroRequerimientos(String ingenieroRequerimientos) {
        this.ingenieroRequerimientos = ingenieroRequerimientos;
    }

    public String getAliadoDesarrollo() {
        return aliadoDesarrollo;
    }

    public void setAliadoDesarrollo(String aliadoDesarrollo) {
        this.aliadoDesarrollo = aliadoDesarrollo;
    }

    public String getAliadoCalidad() {
        return aliadoCalidad;
    }

    public void setAliadoCalidad(String aliadoCalidad) {
        this.aliadoCalidad = aliadoCalidad;
    }

    // =========================================================
    // GETTERS/SETTERS CAMPOS DE COMPATIBILIDAD
    // =========================================================

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getTema() {
        return tema;
    }

    public void setTema(String tema) {
        this.tema = tema;
    }

    public String getOrdenTrabajo() {
        return ordenTrabajo;
    }

    public void setOrdenTrabajo(String ordenTrabajo) {
        this.ordenTrabajo = ordenTrabajo;
    }

    public Integer getPrioridadNegocio() {
        return prioridadNegocio;
    }

    public void setPrioridadNegocio(Integer prioridadNegocio) {
        this.prioridadNegocio = prioridadNegocio;
    }

    public String getAreaImpacto() {
        return areaImpacto;
    }

    public void setAreaImpacto(String areaImpacto) {
        this.areaImpacto = areaImpacto;
    }

    public String getResumenNecesidad() {
        return resumenNecesidad;
    }

    public void setResumenNecesidad(String resumenNecesidad) {
        this.resumenNecesidad = resumenNecesidad;
    }

    public String getExpertoFuncional() {
        return expertoFuncional;
    }

    public void setExpertoFuncional(String expertoFuncional) {
        this.expertoFuncional = expertoFuncional;
    }

    public String getIngenieroRqm() {
        return ingenieroRqm;
    }

    public void setIngenieroRqm(String ingenieroRqm) {
        this.ingenieroRqm = ingenieroRqm;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getPrioridadTecnica() {
        return prioridadTecnica;
    }

    public void setPrioridadTecnica(String prioridadTecnica) {
        this.prioridadTecnica = prioridadTecnica;
    }

    public String getAliado() {
        return aliado;
    }

    public void setAliado(String aliado) {
        this.aliado = aliado;
    }

    public String getCasaQa() {
        return casaQa;
    }

    public void setCasaQa(String casaQa) {
        this.casaQa = casaQa;
    }

    public BigDecimal getCostoDesarrollo() {
        return costoDesarrollo;
    }

    public void setCostoDesarrollo(BigDecimal costoDesarrollo) {
        this.costoDesarrollo = costoDesarrollo;
    }

    public BigDecimal getCostoPruebas() {
        return costoPruebas;
    }

    public void setCostoPruebas(BigDecimal costoPruebas) {
        this.costoPruebas = costoPruebas;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}