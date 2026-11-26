package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import co.com.bancoomeva.backlog.model.EsfuerzoIniciativa;
import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.model.Talento;
import co.com.bancoomeva.backlog.repository.EsfuerzoIniciativaRepository;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;
import co.com.bancoomeva.backlog.repository.TalentoRepository;

@Service
public class EsfuerzoIniciativaService
        implements IEsfuerzoIniciativaService {

    private final EsfuerzoIniciativaRepository
        esfuerzoRepository;

    private final IniciativaRepository
        iniciativaRepository;

    private final TalentoRepository
        talentoRepository;

    public EsfuerzoIniciativaService(
        EsfuerzoIniciativaRepository esfuerzoRepository,
        IniciativaRepository iniciativaRepository,
        TalentoRepository talentoRepository
    ) {

        this.esfuerzoRepository =
            esfuerzoRepository;

        this.iniciativaRepository =
            iniciativaRepository;

        this.talentoRepository =
            talentoRepository;
    }

    @Override
    public List<EsfuerzoIniciativa> listar() {

        return esfuerzoRepository
            .findAll();
    }

    @Override
    public EsfuerzoIniciativa buscarPorId(
        Long id
    ) {

        return esfuerzoRepository
            .findById(id)
            .orElseThrow(
                () -> new RuntimeException(
                    "No se encontró el esfuerzo con id "
                    + id
                )
            );
    }

    @Override
    public List<EsfuerzoIniciativa>
        listarPorTalento(
            Long talentoId
        ) {

        return esfuerzoRepository
            .findByTalentoId(
                talentoId
            );
    }

    @Override
    public List<EsfuerzoIniciativa>
        listarPorIniciativa(
            Long iniciativaId
        ) {

        return esfuerzoRepository
            .findByIniciativaId(
                iniciativaId
            );
    }

    @Override
    public List<EsfuerzoIniciativa>
        listarPorRol(
            String rol
        ) {

        return esfuerzoRepository
            .findByRol(rol);
    }

    @Override
    public List<EsfuerzoIniciativa>
        listarPorTalentoYSprint(
            Long talentoId,
            String sprint
        ) {

        return esfuerzoRepository
            .findByTalentoIdAndIniciativaSprint(
                talentoId,
                sprint
            );
    }

    @Override
    public EsfuerzoIniciativa crear(
        Long iniciativaId,
        Long talentoId,
        EsfuerzoIniciativa esfuerzo
    ) {

        Iniciativa iniciativa =
            iniciativaRepository
                .findById(iniciativaId)
                .orElseThrow(
                    () -> new RuntimeException(
                        "No se encontró la iniciativa con id "
                        + iniciativaId
                    )
                );

        Talento talento =
            talentoRepository
                .findById(talentoId)
                .orElseThrow(
                    () -> new RuntimeException(
                        "No se encontró el talento con id "
                        + talentoId
                    )
                );

        esfuerzo.setId(null);

        esfuerzo.setIniciativa(
            iniciativa
        );

        esfuerzo.setTalento(
            talento
        );

        return esfuerzoRepository.save(
            esfuerzo
        );
    }

    @Override
    public EsfuerzoIniciativa actualizar(
        Long id,
        EsfuerzoIniciativa datos
    ) {

        EsfuerzoIniciativa actual =
            buscarPorId(id);

        actual.setRol(
            datos.getRol()
        );

        actual.setHorasEstimadas(
            datos.getHorasEstimadas()
        );

        actual.setObservacion(
            datos.getObservacion()
        );

        return esfuerzoRepository.save(
            actual
        );
    }

    @Override
    public void eliminar(
        Long id
    ) {

        EsfuerzoIniciativa esfuerzo =
            buscarPorId(id);

        esfuerzoRepository.delete(
            esfuerzo
        );
    }
}