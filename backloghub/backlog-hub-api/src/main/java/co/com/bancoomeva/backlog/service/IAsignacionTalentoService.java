package co.com.bancoomeva.backlog.service;

public interface IAsignacionTalentoService {

    int sincronizarAsignaciones();
    
    public int sincronizarIniciativaPorId(Long iniciativaId);

}