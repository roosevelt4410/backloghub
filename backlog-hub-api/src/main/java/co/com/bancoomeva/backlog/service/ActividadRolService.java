package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import co.com.bancoomeva.backlog.model.ActividadRol;
import co.com.bancoomeva.backlog.repository.ActividadRolRepository;

@Service
public class ActividadRolService
        implements IActividadRolService {

    private final ActividadRolRepository repository;

    public ActividadRolService(
        ActividadRolRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public List<ActividadRol> listar() {

        return repository
            .findByActivoTrueOrderByRolAscNombreAsc();
    }

    @Override
    public List<ActividadRol> listarPorRol(
        String rol
    ) {

        return repository
            .findByRolIgnoreCaseAndActivoTrue(rol);
    }

    @Override
    public ActividadRol crear(
        ActividadRol actividad
    ) {

        actividad.setId(null);

        if (actividad.getActivo() == null) {
            actividad.setActivo(true);
        }

        return repository.save(actividad);
    }

    @Override
    public ActividadRol actualizar(
        Long id,
        ActividadRol datos
    ) {

        ActividadRol actual = repository
            .findById(id)
            .orElseThrow(
                () -> new RuntimeException(
                    "No se encontró la actividad con id " + id
                )
            );

        actual.setRol(datos.getRol());
        actual.setNombre(datos.getNombre());
        actual.setHorasEstimadas(
            datos.getHorasEstimadas()
        );

        if (datos.getActivo() != null) {
            actual.setActivo(datos.getActivo());
        }

        return repository.save(actual);
    }

    @Override
    public void eliminar(Long id) {

        ActividadRol actual = repository
            .findById(id)
            .orElseThrow(
                () -> new RuntimeException(
                    "No se encontró la actividad con id " + id
                )
            );

        // Borrado lógico
        actual.setActivo(false);

        repository.save(actual);
    }
}