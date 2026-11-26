package co.com.bancoomeva.backlog.service;

import java.util.List;

import co.com.bancoomeva.backlog.model.Talento;

public interface ITalentoService {

    List<Talento> listar();

    Talento buscarPorId(Long id);

    List<Talento> listarActivos();

    List<Talento> listarPorRol(String rol);

    Talento crear(Talento talento);

    Talento actualizar(
        Long id,
        Talento talento
    );

    void eliminar(Long id);
}