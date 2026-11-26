package co.com.bancoomeva.backlog.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(
    name = "seguimiento_adjuntos"
)
public class SeguimientoAdjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // SEGUIMIENTO
    // =========================================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "seguimiento_id",
        nullable = false
    )
    private Seguimiento seguimiento;

    // =========================================================
    // ARCHIVO
    // =========================================================

    @Column(
        name = "nombre_archivo",
        nullable = false
    )
    private String nombreArchivo;

    @Column(
        name = "nombre_original"
    )
    private String nombreOriginal;

    @Column(
        name = "tipo_contenido"
    )
    private String tipoContenido;

    @Column(
        name = "tamano_bytes"
    )
    private Long tamanoBytes;

    /*
     * Por ahora guardamos la ubicación.
     *
     * Después esto nos permite cambiar fácilmente
     * almacenamiento local por S3, FileSystem,
     * repositorio documental, etc.
     */
    @Column(
        name = "ruta_archivo",
        nullable = false,
        length = 1000
    )
    private String rutaArchivo;

    // =========================================================
    // AUDITORÍA
    // =========================================================

    @Column(
        name = "created_at",
        updatable = false
    )
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {

        if (createdAt == null) {
            createdAt =
                LocalDateTime.now();
        }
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

    public Seguimiento getSeguimiento() {
        return seguimiento;
    }

    public void setSeguimiento(
        Seguimiento seguimiento
    ) {
        this.seguimiento = seguimiento;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(
        String nombreArchivo
    ) {
        this.nombreArchivo =
            nombreArchivo;
    }

    public String getNombreOriginal() {
        return nombreOriginal;
    }

    public void setNombreOriginal(
        String nombreOriginal
    ) {
        this.nombreOriginal =
            nombreOriginal;
    }

    public String getTipoContenido() {
        return tipoContenido;
    }

    public void setTipoContenido(
        String tipoContenido
    ) {
        this.tipoContenido =
            tipoContenido;
    }

    public Long getTamanoBytes() {
        return tamanoBytes;
    }

    public void setTamanoBytes(
        Long tamanoBytes
    ) {
        this.tamanoBytes =
            tamanoBytes;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(
        String rutaArchivo
    ) {
        this.rutaArchivo =
            rutaArchivo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(
        LocalDateTime createdAt
    ) {
        this.createdAt = createdAt;
    }
}