
package co.com.bancoomeva.backlog.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.model.DemandaResponsableFuncional;
import co.com.bancoomeva.backlog.repository.DemandaResponsableFuncionalRepository;

@Service
@Transactional
public class DemandaResponsableAdminService {

    private final DemandaResponsableFuncionalRepository repository;

    private static final Set<String> CARGOS_MULTIPLES = Set.of(
            "ing. soluciones",
            "ing. requerimientos",
            "ingeniero de soluciones",
            "ingeniero de requerimientos",
            "ingeniero funcional",
            "ing. funcional"
    );

    private static final Set<String> CARGOS_INGENIERO_SOLUCIONES =
            Set.of(
                    "ing. soluciones",
                    "ingeniero de soluciones"
            );

    public DemandaResponsableAdminService(
            DemandaResponsableFuncionalRepository repository) {

        this.repository = repository;
    }

    // =====================================================
    // CONSULTAS GENERALES
    // =====================================================

    @Transactional(readOnly = true)
    public List<DemandaResponsableFuncional> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<DemandaResponsableFuncional> listarPorEquipo(
            String equipo) {

        return repository.buscarPorEquipo(
                validar(equipo, "equipoDestino")
        );
    }

    @Transactional(readOnly = true)
    public DemandaResponsableFuncional obtener(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Responsable no encontrado: " + id
                ));
    }

    // =====================================================
    // NUEVO: CONSULTAR INGENIEROS POR FRENTE
    // =====================================================

    @Transactional(readOnly = true)
    public List<DemandaResponsableFuncional>
            listarIngenierosPorFrente(String frente) {

        frente = validar(frente, "frente");

        return repository.buscarIngenierosPorFrente(frente);
    }

    // =====================================================
    // CREAR RESPONSABLE
    // =====================================================

    public DemandaResponsableFuncional crear(
            String equipo,
            String cargo,
            String username) {

        equipo = validar(equipo, "equipoDestino");
        cargo = validar(cargo, "cargoFuncional");
        username = validar(username, "username");

        validarAsignacion(null, equipo, cargo, username);

        DemandaResponsableFuncional responsable =
                new DemandaResponsableFuncional();

        responsable.setEquipoDestino(equipo);
        responsable.setCargoFuncional(cargo);
        responsable.setUsername(username);
        responsable.setActivo(true);

        return repository.save(responsable);
    }

    // =====================================================
    // ACTUALIZAR RESPONSABLE
    // =====================================================

    public DemandaResponsableFuncional actualizar(
            Long id,
            String equipo,
            String cargo,
            String username) {

        DemandaResponsableFuncional responsable = obtener(id);

        equipo = validar(equipo, "equipoDestino");
        cargo = validar(cargo, "cargoFuncional");
        username = validar(username, "username");

        if (Boolean.TRUE.equals(responsable.getActivo())) {
            validarAsignacion(id, equipo, cargo, username);
        }

        responsable.setEquipoDestino(equipo);
        responsable.setCargoFuncional(cargo);
        responsable.setUsername(username);

        return repository.save(responsable);
    }

    // =====================================================
    // ACTIVAR / DESACTIVAR RESPONSABLE
    // =====================================================

    public DemandaResponsableFuncional cambiarEstado(
            Long id,
            boolean activo) {

        DemandaResponsableFuncional responsable = obtener(id);

        if (activo) {
            validarAsignacion(
                    id,
                    validar(
                            responsable.getEquipoDestino(),
                            "equipoDestino"
                    ),
                    validar(
                            responsable.getCargoFuncional(),
                            "cargoFuncional"
                    ),
                    validar(
                            responsable.getUsername(),
                            "username"
                    )
            );
        }

        responsable.setActivo(activo);

        return repository.save(responsable);
    }

    // =====================================================
    // VALIDACIÓN CENTRALIZADA
    // =====================================================

    private void validarAsignacion(
            Long idActual,
            String equipo,
            String cargo,
            String username) {

        // 1. Evitar duplicados en el mismo frente y cargo.

        List<DemandaResponsableFuncional> existentes =
                repository.buscarResponsables(equipo, cargo);

        List<DemandaResponsableFuncional> otrosActivos =
                existentes.stream()
                        .filter(r -> idActual == null
                                || !idActual.equals(r.getId()))
                        .filter(r -> Boolean.TRUE.equals(r.getActivo()))
                        .toList();

        boolean usuarioDuplicado = otrosActivos.stream()
                .anyMatch(r ->
                        normalizar(r.getUsername())
                                .equals(normalizar(username))
                );

        if (usuarioDuplicado) {
            throw conflicto(
                    "El usuario " + username
                    + " ya tiene una asignación activa "
                    + "para el cargo " + cargo
                    + " en el frente " + equipo
            );
        }

        // 2. Mantener la regla de un responsable único
        // para cargos que no admiten múltiples usuarios.

        boolean cargoMultiple =
                CARGOS_MULTIPLES.contains(normalizar(cargo));

        if (!cargoMultiple && !otrosActivos.isEmpty()) {
            throw conflicto(
                    "El cargo " + cargo
                    + " ya tiene un responsable activo "
                    + "en el frente " + equipo
            );
        }

        // 3. NUEVA REGLA:
        // Un Ingeniero de Soluciones solamente puede
        // pertenecer a un frente de negocio.

        if (esIngenieroSoluciones(cargo)) {
            validarFrenteExclusivo(
                    idActual,
                    equipo,
                    username
            );
        }
    }

    // =====================================================
    // NUEVO: EXCLUSIVIDAD DE FRENTE
    // =====================================================

    private void validarFrenteExclusivo(
            Long idActual,
            String frente,
            String username) {

        List<DemandaResponsableFuncional> asignaciones =
                repository.buscarFrentesIngeniero(username);

        for (DemandaResponsableFuncional asignacion
                : asignaciones) {

            // Ignorar el registro que se está editando.

            if (idActual != null
                    && idActual.equals(asignacion.getId())) {
                continue;
            }

            // Solo se admiten asignaciones activas
            // en el mismo frente de negocio.

            if (!normalizar(asignacion.getEquipoDestino())
                    .equals(normalizar(frente))) {

                throw conflicto(
                        "El Ingeniero de Soluciones "
                        + username
                        + " ya pertenece al frente "
                        + asignacion.getEquipoDestino()
                        + ". No puede asignarse al frente "
                        + frente
                        + " mientras tenga activa "
                        + "la asignación anterior."
                );
            }
        }
    }

    // =====================================================
    // VALIDAR TIPO DE CARGO
    // =====================================================

    private boolean esIngenieroSoluciones(String cargo) {

        return CARGOS_INGENIERO_SOLUCIONES.contains(
                normalizar(cargo)
        );
    }

    // =====================================================
    // VALIDACIONES GENERALES
    // =====================================================

    private String validar(String valor, String campo) {

        if (valor == null || valor.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El campo " + campo + " es obligatorio"
            );
        }

        String limpio = valor.trim();

        if (limpio.length() > 150) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El campo " + campo
                    + " supera 150 caracteres"
            );
        }

        return limpio;
    }

    private String normalizar(String valor) {

        return valor == null
                ? ""
                : valor.trim().toLowerCase(Locale.ROOT);
    }

    private ResponseStatusException conflicto(String mensaje) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                mensaje
        );
    }
}
