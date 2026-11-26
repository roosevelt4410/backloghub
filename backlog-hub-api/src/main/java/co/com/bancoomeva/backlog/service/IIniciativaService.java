package co.com.bancoomeva.backlog.service;

import java.util.List;

import co.com.bancoomeva.backlog.model.Iniciativa;

public interface IIniciativaService {

    List<Iniciativa> listar();

    Iniciativa buscarPorId(Long id);

    Iniciativa buscarPorNumero(Integer numero);

    /** Creación tradicional: conserva la generación automática de WO. */
    Iniciativa crear(Iniciativa iniciativa);

    /** Crea una solicitud de Demanda sin WO ni consumo del consecutivo. */
    Iniciativa crearSolicitudDemanda(Iniciativa iniciativa);

    Iniciativa actualizar(Long id, Iniciativa iniciativa);

    void eliminar(Long id);
}
