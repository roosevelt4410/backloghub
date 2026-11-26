package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.com.bancoomeva.backlog.model.Epica;
import co.com.bancoomeva.backlog.repository.EpicaRepository;

@Service
public class EpicaService {

    private final EpicaRepository epicaRepository;

    public EpicaService(
        EpicaRepository epicaRepository
    ) {
        this.epicaRepository = epicaRepository;
    }

    // =========================================================
    // CONSULTAR TODAS
    // =========================================================

    @Transactional(readOnly = true)
    public List<Epica> listarTodas() {

        return epicaRepository
            .findAllByOrderByNombreAsc();
    }

    // =========================================================
    // CONSULTAR ACTIVAS
    // =========================================================

    @Transactional(readOnly = true)
    public List<Epica> listarActivas() {

        return epicaRepository
            .findByEstadoIgnoreCaseOrderByNombreAsc(
                "ACTIVA"
            );
    }

    // =========================================================
    // CONSULTAR POR ID
    // =========================================================

    @Transactional(readOnly = true)
    public Epica buscarPorId(
        Long id
    ) {

        return epicaRepository
            .findById(id)
            .orElseThrow(
                () -> new IllegalArgumentException(
                    "No existe la épica con id " + id
                )
            );
    }

    // =========================================================
    // CREAR
    // =========================================================

    @Transactional
    public Epica crear(
        Epica epica
    ) {

        if (
            epica.getNombre() == null ||
            epica.getNombre().isBlank()
        ) {
            throw new IllegalArgumentException(
                "El nombre de la épica es obligatorio."
            );
        }

        String nombre =
            epica.getNombre().trim();

        if (
            epicaRepository
                .existsByNombreIgnoreCase(nombre)
        ) {
            throw new IllegalArgumentException(
                "Ya existe una épica con el nombre: "
                    + nombre
            );
        }

        epica.setId(null);
        epica.setNombre(nombre);

        if (
            epica.getEstado() == null ||
            epica.getEstado().isBlank()
        ) {
            epica.setEstado("ACTIVA");
        }

        return epicaRepository.save(epica);
    }

    // =========================================================
    // ACTUALIZAR
    // =========================================================

    @Transactional
    public Epica actualizar(
        Long id,
        Epica datos
    ) {

        Epica actual =
            buscarPorId(id);

        if (
            datos.getNombre() == null ||
            datos.getNombre().isBlank()
        ) {
            throw new IllegalArgumentException(
                "El nombre de la épica es obligatorio."
            );
        }

        String nuevoNombre =
            datos.getNombre().trim();

        epicaRepository
            .findByNombreIgnoreCase(nuevoNombre)
            .ifPresent(
                existente -> {

                    if (
                        !existente.getId()
                            .equals(id)
                    ) {
                        throw new IllegalArgumentException(
                            "Ya existe una épica con el nombre: "
                                + nuevoNombre
                        );
                    }
                }
            );

        actual.setNombre(
            nuevoNombre
        );

        actual.setDescripcion(
            datos.getDescripcion()
        );

        if (
            datos.getEstado() != null &&
            !datos.getEstado().isBlank()
        ) {
            actual.setEstado(
                datos.getEstado()
            );
        }

        return epicaRepository.save(actual);
    }
}