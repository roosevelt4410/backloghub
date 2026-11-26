package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import co.com.bancoomeva.backlog.model.Talento;
import co.com.bancoomeva.backlog.repository.TalentoRepository;

@Service
public class TalentoService
        implements ITalentoService {

    private final TalentoRepository talentoRepository;

    public TalentoService(
        TalentoRepository talentoRepository
    ) {
        this.talentoRepository =
            talentoRepository;
    }

    @Override
    public List<Talento> listar() {

        return talentoRepository.findAll();
    }

    @Override
    public Talento buscarPorId(
        Long id
    ) {

        return talentoRepository
            .findById(id)
            .orElseThrow(
                () -> new RuntimeException(
                    "No se encontró el talento con id "
                    + id
                )
            );
    }

    @Override
    public List<Talento> listarActivos() {

        return talentoRepository
            .findByActivoTrue();
    }

    @Override
    public List<Talento> listarPorRol(
        String rol
    ) {

        return talentoRepository
            .findByRol(rol);
    }

    @Override
    public Talento crear(
        Talento talento
    ) {

        talento.setId(null);

        if (talento.getActivo() == null) {
            talento.setActivo(true);
        }

        return talentoRepository.save(
            talento
        );
    }

    @Override
    public Talento actualizar(
        Long id,
        Talento datos
    ) {

        Talento actual =
            buscarPorId(id);

        actual.setNombre(
            datos.getNombre()
        );

        actual.setRol(
            datos.getRol()
        );

        actual.setCorreo(
            datos.getCorreo()
        );

        actual.setActivo(
            datos.getActivo()
        );

        return talentoRepository.save(
            actual
        );
    }

    @Override
    public void eliminar(
        Long id
    ) {

        Talento talento =
            buscarPorId(id);

        talentoRepository.delete(
            talento
        );
    }
}