package co.com.bancoomeva.backlog.config;

import java.util.List;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.model.Talento;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;
import co.com.bancoomeva.backlog.repository.TalentoRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Component
@Order(2)
@ConditionalOnProperty(
	    name = "backlog.dataloader.enabled",
	    havingValue = "true"
	)
public class TalentoDataLoader
        implements CommandLineRunner {

    private static final String EXPERTO_FUNCIONAL =
        "EXPERTO_FUNCIONAL";

    private static final String EXPERTO_TECNICO =
        "EXPERTO_TECNICO";

    private static final String INGENIERO_SOLUCIONES =
        "INGENIERO_SOLUCIONES";

    private static final String INGENIERO_RQM =
        "INGENIERO_RQM";

    private final IniciativaRepository iniciativaRepository;

    private final TalentoRepository talentoRepository;

    public TalentoDataLoader(
        IniciativaRepository iniciativaRepository,
        TalentoRepository talentoRepository
    ) {
        this.iniciativaRepository =
            iniciativaRepository;

        this.talentoRepository =
            talentoRepository;
    }

    @Override
    public void run(String... args) {

        List<Iniciativa> iniciativas =
            iniciativaRepository.findAll();

        if (iniciativas.isEmpty()) {

            System.out.println(
                "Backlog Hub: no existen iniciativas. "
                + "No se ejecutará la carga de talentos."
            );

            return;
        }

        System.out.println(
            "Backlog Hub: iniciando sincronización "
            + "de talentos desde iniciativas..."
        );

        int creados = 0;

        for (Iniciativa iniciativa : iniciativas) {

            creados += registrarTalento(
                iniciativa.getExpertoFuncional(),
                EXPERTO_FUNCIONAL
            );

            creados += registrarTalento(
                iniciativa.getExpertoTecnico(),
                EXPERTO_TECNICO
            );

            creados += registrarTalento(
                iniciativa.getIngenieroSoluciones(),
                INGENIERO_SOLUCIONES
            );

            creados += registrarTalento(
                iniciativa.getIngenieroRqm(),
                INGENIERO_RQM
            );
        }

        long totalTalentos =
            talentoRepository.count();

        System.out.println(
            "Backlog Hub: sincronización de talentos completada."
        );

        System.out.println(
            "Backlog Hub: talentos nuevos creados: "
            + creados
        );

        System.out.println(
            "Backlog Hub: total registros de talento: "
            + totalTalentos
        );
    }

    private int registrarTalento(
        String nombre,
        String rol
    ) {

        String nombreNormalizado =
            normalizarNombre(nombre);

        if (nombreNormalizado == null) {
            return 0;
        }

        boolean existe =
            talentoRepository
                .existsByNombreAndRol(
                    nombreNormalizado,
                    rol
                );

        if (existe) {
            return 0;
        }

        Talento talento =
            new Talento();

        talento.setNombre(
            nombreNormalizado
        );

        talento.setRol(
            rol
        );

        talento.setCorreo(null);

        talento.setActivo(true);

        talentoRepository.save(
            talento
        );

        return 1;
    }

    private String normalizarNombre(
        String nombre
    ) {

        if (nombre == null) {
            return null;
        }

        String normalizado =
            nombre
                .trim()
                .replaceAll(
                    "\\s+",
                    " "
                );

        if (normalizado.isBlank()) {
            return null;
        }

        return normalizado;
    }
}