package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import co.com.bancoomeva.backlog.model.CapacidadTalento;
import co.com.bancoomeva.backlog.model.Talento;
import co.com.bancoomeva.backlog.repository.CapacidadTalentoRepository;
import co.com.bancoomeva.backlog.repository.TalentoRepository;

@Service
public class CapacidadTalentoService
        implements ICapacidadTalentoService {

    private final CapacidadTalentoRepository
        capacidadRepository;

    private final TalentoRepository
        talentoRepository;

    public CapacidadTalentoService(
        CapacidadTalentoRepository capacidadRepository,
        TalentoRepository talentoRepository
    ) {

        this.capacidadRepository =
            capacidadRepository;

        this.talentoRepository =
            talentoRepository;
    }

    @Override
    public List<CapacidadTalento> listar() {

        return capacidadRepository
            .findAll();
    }

    @Override
    public CapacidadTalento buscarPorId(
        Long id
    ) {

        return capacidadRepository
            .findById(id)
            .orElseThrow(
                () -> new RuntimeException(
                    "No se encontró la capacidad con id "
                    + id
                )
            );
    }

    @Override
    public List<CapacidadTalento>
        listarPorPeriodo(
            String periodo
        ) {

        return capacidadRepository
            .findByPeriodo(periodo);
    }

    @Override
    public List<CapacidadTalento>
        listarPorTalento(
            Long talentoId
        ) {

        return capacidadRepository
            .findByTalentoId(
                talentoId
            );
    }

    @Override
    public CapacidadTalento
        buscarPorTalentoYPeriodo(
            Long talentoId,
            String periodo
        ) {

        return capacidadRepository
            .findByTalentoIdAndPeriodo(
                talentoId,
                periodo
            )
            .orElseThrow(
                () -> new RuntimeException(
                    "No existe capacidad para el talento "
                    + talentoId
                    + " en el periodo "
                    + periodo
                )
            );
    }

    @Override
    public CapacidadTalento crear(
        Long talentoId,
        CapacidadTalento capacidad
    ) {

        Talento talento =
            talentoRepository
                .findById(talentoId)
                .orElseThrow(
                    () -> new RuntimeException(
                        "No se encontró el talento con id "
                        + talentoId
                    )
                );

        boolean yaExiste =
            capacidadRepository
                .findByTalentoIdAndPeriodo(
                    talentoId,
                    capacidad.getPeriodo()
                )
                .isPresent();

        if (yaExiste) {

            throw new RuntimeException(
                "El talento "
                + talentoId
                + " ya tiene capacidad registrada para "
                + capacidad.getPeriodo()
            );
        }

        capacidad.setId(null);
        capacidad.setTalento(talento);

        return capacidadRepository.save(
            capacidad
        );
    }

    @Override
    public CapacidadTalento actualizar(
        Long id,
        CapacidadTalento datos
    ) {

        CapacidadTalento actual =
            buscarPorId(id);

        actual.setPeriodo(
            datos.getPeriodo()
        );

        actual.setHorasDisponibles(
            datos.getHorasDisponibles()
        );

        actual.setObservacion(
            datos.getObservacion()
        );

        return capacidadRepository.save(
            actual
        );
    }

    @Override
    public void eliminar(
        Long id
    ) {

        CapacidadTalento capacidad =
            buscarPorId(id);

        capacidadRepository.delete(
            capacidad
        );
    }
}