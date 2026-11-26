package co.com.bancoomeva.backlog.config;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.model.IniciativaTalento;
import co.com.bancoomeva.backlog.model.Talento;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;
import co.com.bancoomeva.backlog.repository.IniciativaTalentoRepository;
import co.com.bancoomeva.backlog.repository.TalentoRepository;

@Component
@Order(3)
@ConditionalOnProperty(
	    name = "backlog.dataloader.enabled",
	    havingValue = "true"
	)
public class IniciativaTalentoDataLoader
        implements CommandLineRunner {

    private static final String EXPERTO_FUNCIONAL =
        "EXPERTO_FUNCIONAL";

    private static final String EXPERTO_TECNICO =
        "EXPERTO_TECNICO";

    private static final String INGENIERO_SOLUCIONES =
        "INGENIERO_SOLUCIONES";

    private static final String INGENIERO_RQM =
        "INGENIERO_RQM";

    private final IniciativaRepository
        iniciativaRepository;

    private final TalentoRepository
        talentoRepository;

    private final IniciativaTalentoRepository
        iniciativaTalentoRepository;

    public IniciativaTalentoDataLoader(
        IniciativaRepository iniciativaRepository,
        TalentoRepository talentoRepository,
        IniciativaTalentoRepository iniciativaTalentoRepository
    ) {

        this.iniciativaRepository =
            iniciativaRepository;

        this.talentoRepository =
            talentoRepository;

        this.iniciativaTalentoRepository =
            iniciativaTalentoRepository;
    }

    @Override
    @Transactional
    public void run(
        String... args
    ) {

        List<Iniciativa> iniciativas =
            iniciativaRepository.findAll();

        if (iniciativas.isEmpty()) {

            System.out.println(
                "Backlog Hub: no existen iniciativas. "
                + "No se crearán relaciones "
                + "iniciativa-talento."
            );

            return;
        }

        System.out.println(
            "Backlog Hub: iniciando sincronización "
            + "de relaciones iniciativa-talento..."
        );

        int creadas = 0;
        int noEncontradas = 0;

        for (
            Iniciativa iniciativa :
                iniciativas
        ) {

            ResultadoRegistro resultado;

            // =============================================
            // EXPERTO FUNCIONAL
            // =============================================

            resultado =
                registrarRelacion(
                    iniciativa,
                    iniciativa
                        .getExpertoFuncional(),
                    EXPERTO_FUNCIONAL
                );

            creadas +=
                resultado.creadas();

            noEncontradas +=
                resultado.noEncontradas();

            // =============================================
            // EXPERTO TÉCNICO
            // =============================================

            resultado =
                registrarRelacion(
                    iniciativa,
                    iniciativa
                        .getExpertoTecnico(),
                    EXPERTO_TECNICO
                );

            creadas +=
                resultado.creadas();

            noEncontradas +=
                resultado.noEncontradas();

            // =============================================
            // INGENIERO SOLUCIONES
            // =============================================

            resultado =
                registrarRelacion(
                    iniciativa,
                    iniciativa
                        .getIngenieroSoluciones(),
                    INGENIERO_SOLUCIONES
                );

            creadas +=
                resultado.creadas();

            noEncontradas +=
                resultado.noEncontradas();

            // =============================================
            // INGENIERO RQM
            // =============================================

            resultado =
                registrarRelacion(
                    iniciativa,
                    iniciativa
                        .getIngenieroRqm(),
                    INGENIERO_RQM
                );

            creadas +=
                resultado.creadas();

            noEncontradas +=
                resultado.noEncontradas();
        }

        long total =
            iniciativaTalentoRepository
                .count();

        System.out.println(
            "Backlog Hub: sincronización "
            + "iniciativa-talento completada."
        );

        System.out.println(
            "Backlog Hub: relaciones nuevas creadas: "
            + creadas
        );

        System.out.println(
            "Backlog Hub: responsables no encontrados: "
            + noEncontradas
        );

        System.out.println(
            "Backlog Hub: total relaciones "
            + "iniciativa-talento: "
            + total
        );
    }

    private ResultadoRegistro registrarRelacion(
        Iniciativa iniciativa,
        String nombre,
        String rol
    ) {

        String nombreNormalizado =
            normalizarNombre(
                nombre
            );

        if (nombreNormalizado == null) {

            return new ResultadoRegistro(
                0,
                0
            );
        }

        Optional<Talento> talentoOpt =
            talentoRepository
                .findByNombreAndRol(
                    nombreNormalizado,
                    rol
                );

        if (talentoOpt.isEmpty()) {

            System.out.println(
                "Backlog Hub: talento no encontrado -> "
                + nombreNormalizado
                + " | "
                + rol
                + " | iniciativa "
                + iniciativa.getNumero()
            );

            return new ResultadoRegistro(
                0,
                1
            );
        }

        Talento talento =
            talentoOpt.get();

        boolean existe =
            iniciativaTalentoRepository
                .existsByIniciativaIdAndTalentoIdAndRol(
                    iniciativa.getId(),
                    talento.getId(),
                    rol
                );

        if (existe) {

            return new ResultadoRegistro(
                0,
                0
            );
        }

        IniciativaTalento relacion =
            new IniciativaTalento();

        relacion.setIniciativa(
            iniciativa
        );

        relacion.setTalento(
            talento
        );

        relacion.setRol(
            rol
        );

        relacion.setActivo(
            true
        );

        iniciativaTalentoRepository.save(
            relacion
        );

        return new ResultadoRegistro(
            1,
            0
        );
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

    private record ResultadoRegistro(
        int creadas,
        int noEncontradas
    ) {
    }
}