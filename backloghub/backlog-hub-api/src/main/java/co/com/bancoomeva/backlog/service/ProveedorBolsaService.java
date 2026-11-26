
package co.com.bancoomeva.backlog.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import co.com.bancoomeva.backlog.dto.proveedor.ProveedorRequests;
import co.com.bancoomeva.backlog.dto.proveedor.ProveedorResponses;
import co.com.bancoomeva.backlog.model.Proveedor;
import co.com.bancoomeva.backlog.model.ProveedorBolsaHoras;
import co.com.bancoomeva.backlog.model.ProveedorBolsaTarifa;
import co.com.bancoomeva.backlog.model.ProveedorBolsaEjecucion;
import co.com.bancoomeva.backlog.repository.ProveedorRepository;
import co.com.bancoomeva.backlog.repository.ProveedorBolsaHorasRepository;
import co.com.bancoomeva.backlog.repository.ProveedorBolsaTarifaRepository;
import co.com.bancoomeva.backlog.repository.ProveedorBolsaEjecucionRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

@Service
public class ProveedorBolsaService {

    private final ProveedorRepository proveedores;
    private final ProveedorBolsaHorasRepository bolsas;
    private final ProveedorBolsaTarifaRepository tarifas;
    private final ProveedorBolsaEjecucionRepository ejecuciones;

    @PersistenceContext
    private EntityManager entityManager;

    public ProveedorBolsaService(
            ProveedorRepository proveedores,
            ProveedorBolsaHorasRepository bolsas,
            ProveedorBolsaTarifaRepository tarifas,
            ProveedorBolsaEjecucionRepository ejecuciones) {

        this.proveedores = proveedores;
        this.bolsas = bolsas;
        this.tarifas = tarifas;
        this.ejecuciones = ejecuciones;
    }

    // =============================================
    // CONSULTAS DE BOLSAS
    // =============================================

    @Transactional(readOnly = true)
    public List<ProveedorResponses.Bolsa> listar() {
        return bolsas.findAllByOrderByFechaCreacionDesc()
                .stream()
                .map(this::toBolsa)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProveedorResponses.Bolsa> listarPorProveedor(
            Long proveedorId) {

        buscarProveedor(proveedorId);

        return bolsas.findByProveedorIdOrderByFechaCreacionDesc(
                proveedorId)
                .stream()
                .map(this::toBolsa)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProveedorResponses.Bolsa obtener(Long id) {
        return toBolsa(buscarBolsa(id));
    }

    // =============================================
    // CREAR Y ACTUALIZAR BOLSAS
    // =============================================

    @Transactional
    public ProveedorResponses.Bolsa guardarBolsa(
            Long id,
            ProveedorRequests.Bolsa request) {

        if (request == null) {
            throw error(HttpStatus.BAD_REQUEST,
                    "Datos de bolsa requeridos");
        }

        ProveedorBolsaHoras bolsa = id == null
                ? new ProveedorBolsaHoras()
                : bloquearBolsa(id);

        Proveedor proveedor = buscarProveedor(request.proveedorId());

        if (!Boolean.TRUE.equals(proveedor.getActivo())) {
            throw error(HttpStatus.BAD_REQUEST,
                    "El proveedor se encuentra inactivo");
        }

        validarReferencia(
                "catalogo_valor",
                request.servicioCatalogoValorId());

        validarReferencia(
                "organizacion_direccion",
                request.direccionId());

        if (request.equipoId() != null) {
            validarReferencia(
                    "organizacion_equipo",
                    request.equipoId());
        }

        if (request.fechaInicio() == null
                || request.fechaFin() == null
                || request.fechaFin().isBefore(request.fechaInicio())) {
            throw error(HttpStatus.BAD_REQUEST,
                    "El rango de fechas de la bolsa no es válido");
        }

        positivo(request.horasContratadas(),
                "Horas contratadas");

        noNegativo(request.horasEjecutadasIniciales(),
                "Horas ejecutadas iniciales");

        String tipoTarifa = requerido(
                request.tipoTarifa(), "Tipo de tarifa").toUpperCase(Locale.ROOT);

        if (!tipoTarifa.equals("UNICA")
                && !tipoTarifa.equals("POR_PERFIL")) {
            throw error(HttpStatus.BAD_REQUEST,
                    "El tipo de tarifa debe ser UNICA o POR_PERFIL");
        }

        if (tipoTarifa.equals("UNICA")) {
            noNegativo(request.tarifaHora(), "Tarifa por hora");
        } else if (request.tarifaHora() != null) {
            throw error(HttpStatus.BAD_REQUEST,
                    "La tarifa por hora debe ser nula cuando el tipo es POR_PERFIL");
        }

        if (request.activa() == null) {
            throw error(HttpStatus.BAD_REQUEST,
                    "El estado de la bolsa es obligatorio");
        }

        if (id != null && ejecuciones.existsByBolsaId(id)) {
            if (!bolsa.getProveedorId().equals(request.proveedorId())
                    || !bolsa.getTipoTarifa().equals(tipoTarifa)) {
                throw error(HttpStatus.CONFLICT,
                        "No se puede cambiar el proveedor o tipo de tarifa de una bolsa con ejecuciones");
            }
        }

        if (id != null && !bolsa.getTipoTarifa().equals(tipoTarifa)
                && !tarifas.findByBolsaIdOrderByPerfilAsc(id).isEmpty()) {
            throw error(HttpStatus.CONFLICT,
                    "La bolsa tiene tarifas por perfil registradas");
        }

        BigDecimal horasRegistradas = id == null
                ? BigDecimal.ZERO
                : ejecuciones.sumarHorasEjecutadas(id);

        BigDecimal consumo = request.horasEjecutadasIniciales()
                .add(horasRegistradas);

        if (consumo.compareTo(request.horasContratadas()) > 0) {
            throw error(HttpStatus.CONFLICT,
                    "Las horas consumidas superan las contratadas");
        }

        bolsa.setProveedorId(request.proveedorId());
        bolsa.setServicioCatalogoValorId(
                request.servicioCatalogoValorId());
        bolsa.setDireccionId(request.direccionId());
        bolsa.setEquipoId(request.equipoId());
        bolsa.setNumeroContrato(request.numeroContrato());
        bolsa.setFechaInicio(request.fechaInicio());
        bolsa.setFechaFin(request.fechaFin());
        bolsa.setHorasContratadas(request.horasContratadas());
        bolsa.setHorasEjecutadasIniciales(
                request.horasEjecutadasIniciales());
        bolsa.setTipoTarifa(tipoTarifa);
        bolsa.setTarifaHora(request.tarifaHora());
        bolsa.setActiva(request.activa());
        bolsa.setFechaActualizacion(LocalDateTime.now());

        return toBolsa(bolsas.save(bolsa));
    }

    @Transactional
    public ProveedorResponses.Bolsa cambiarEstadoBolsa(
            Long id,
            ProveedorRequests.Estado request) {

        if (request == null || request.activo() == null) {
            throw error(HttpStatus.BAD_REQUEST, "Estado requerido");
        }

        ProveedorBolsaHoras bolsa = bloquearBolsa(id);
        bolsa.setActiva(request.activo());
        bolsa.setFechaActualizacion(LocalDateTime.now());

        return toBolsa(bolsas.save(bolsa));
    }

    // =============================================
    // TARIFAS POR PERFIL
    // =============================================

    @Transactional(readOnly = true)
    public List<ProveedorResponses.Tarifa> listarTarifas(
            Long bolsaId) {

        buscarBolsa(bolsaId);

        return tarifas.findByBolsaIdOrderByPerfilAsc(bolsaId)
                .stream()
                .map(this::toTarifa)
                .toList();
    }

    @Transactional
    public ProveedorResponses.Tarifa guardarTarifa(
            Long bolsaId,
            Long id,
            ProveedorRequests.Tarifa request) {

        if (request == null) {
            throw error(HttpStatus.BAD_REQUEST,
                    "Datos de tarifa requeridos");
        }

        ProveedorBolsaHoras bolsa = bloquearBolsa(bolsaId);

        if (!"POR_PERFIL".equals(bolsa.getTipoTarifa())) {
            throw error(HttpStatus.BAD_REQUEST,
                    "La bolsa no maneja tarifas por perfil");
        }

        String perfil = requerido(
                request.perfil(), "Perfil").toUpperCase(Locale.ROOT);

        noNegativo(request.tarifaHora(), "Tarifa por hora");

        if (request.activo() == null) {
            throw error(HttpStatus.BAD_REQUEST, "Estado requerido");
        }

        boolean duplicado = id == null
                ? tarifas.existsByBolsaIdAndPerfil(bolsaId, perfil)
                : tarifas.existsByBolsaIdAndPerfilAndIdNot(
                        bolsaId, perfil, id);

        if (duplicado) {
            throw error(HttpStatus.CONFLICT,
                    "Ya existe una tarifa para ese perfil");
        }

        ProveedorBolsaTarifa tarifa;

        if (id == null) {
            tarifa = new ProveedorBolsaTarifa();
            tarifa.setBolsaId(bolsaId);
        } else {
            tarifa = buscarTarifa(id);

            if (!tarifa.getBolsaId().equals(bolsaId)) {
                throw error(HttpStatus.BAD_REQUEST,
                        "La tarifa no pertenece a la bolsa");
            }
        }

        tarifa.setPerfil(perfil);
        tarifa.setTarifaHora(request.tarifaHora());
        tarifa.setActivo(request.activo());
        tarifa.setFechaActualizacion(LocalDateTime.now());

        return toTarifa(tarifas.save(tarifa));
    }

    // =============================================
    // EJECUCIONES
    // =============================================

    @Transactional(readOnly = true)
    public List<ProveedorResponses.Ejecucion> listarEjecuciones(
            Long bolsaId) {

        buscarBolsa(bolsaId);

        return ejecuciones
                .findByBolsaIdOrderByFechaEjecucionDesc(bolsaId)
                .stream()
                .map(this::toEjecucion)
                .toList();
    }

    @Transactional
    public ProveedorResponses.Ejecucion registrarEjecucion(
            ProveedorRequests.Ejecucion request,
            String usuario) {

        if (request == null) {
            throw error(HttpStatus.BAD_REQUEST,
                    "Datos de ejecución requeridos");
        }

        String registradoPor = requerido(
                usuario, "Usuario autenticado");

        // Bloqueo exclusivo de la bolsa durante el consumo.
        ProveedorBolsaHoras bolsa = bloquearBolsa(request.bolsaId());

        if (!Boolean.TRUE.equals(bolsa.getActiva())) {
            throw error(HttpStatus.BAD_REQUEST,
                    "La bolsa se encuentra inactiva");
        }

        if (!Boolean.TRUE.equals(
                buscarProveedor(bolsa.getProveedorId()).getActivo())) {
            throw error(HttpStatus.BAD_REQUEST,
                    "El proveedor se encuentra inactivo");
        }

        validarReferencia("iniciativas", request.iniciativaId());

        LocalDate fecha = request.fechaEjecucion();

        if (fecha == null
                || fecha.isBefore(bolsa.getFechaInicio())
                || fecha.isAfter(bolsa.getFechaFin())) {
            throw error(HttpStatus.BAD_REQUEST,
                    "La fecha de ejecución está fuera de la vigencia de la bolsa");
        }

        positivo(request.horasEjecutadas(),
                "Horas ejecutadas");

        BigDecimal tarifaAplicada;
        Long tarifaPerfilId = null;

        if ("POR_PERFIL".equals(bolsa.getTipoTarifa())) {

            if (request.tarifaPerfilId() == null) {
                throw error(HttpStatus.BAD_REQUEST,
                        "Debe seleccionar una tarifa por perfil");
            }

            ProveedorBolsaTarifa tarifa =
                    buscarTarifa(request.tarifaPerfilId());

            if (!tarifa.getBolsaId().equals(bolsa.getId())
                    || !Boolean.TRUE.equals(tarifa.getActivo())) {
                throw error(HttpStatus.BAD_REQUEST,
                        "La tarifa no pertenece a la bolsa o está inactiva");
            }

            tarifaAplicada = tarifa.getTarifaHora();
            tarifaPerfilId = tarifa.getId();

        } else if ("UNICA".equals(bolsa.getTipoTarifa())) {

            if (request.tarifaPerfilId() != null) {
                throw error(HttpStatus.BAD_REQUEST,
                        "Una bolsa de tarifa única no admite tarifa por perfil");
            }

            tarifaAplicada = bolsa.getTarifaHora();

        } else {
            throw error(HttpStatus.BAD_REQUEST,
                    "Tipo de tarifa no reconocido");
        }

        noNegativo(tarifaAplicada, "Tarifa aplicada");

        BigDecimal disponibles = calcularDisponibles(bolsa);

        if (request.horasEjecutadas().compareTo(disponibles) > 0) {
            throw error(HttpStatus.CONFLICT,
                    "Horas insuficientes. Disponibles: " + disponibles);
        }

        BigDecimal valor = request.horasEjecutadas()
                .multiply(tarifaAplicada)
                .setScale(2, RoundingMode.HALF_UP);

        ProveedorBolsaEjecucion ejecucion =
                new ProveedorBolsaEjecucion();

        ejecucion.setBolsaId(bolsa.getId());
        ejecucion.setIniciativaId(request.iniciativaId());
        ejecucion.setTarifaPerfilId(tarifaPerfilId);
        ejecucion.setFechaEjecucion(fecha);
        ejecucion.setHorasEjecutadas(request.horasEjecutadas());
        ejecucion.setTarifaHoraAplicada(tarifaAplicada);
        ejecucion.setValorEjecutado(valor);
        ejecucion.setObservacion(request.observacion());
        ejecucion.setRegistradoPor(registradoPor);

        return toEjecucion(ejecuciones.save(ejecucion));
    }

    // =============================================
    // RESUMEN Y DISPONIBILIDAD
    // =============================================

    @Transactional(readOnly = true)
    public ProveedorResponses.ResumenBolsa obtenerResumen(
            Long bolsaId) {

        return construirResumen(buscarBolsa(bolsaId));
    }

    @Transactional(readOnly = true)
    public ProveedorResponses.DetalleBolsa obtenerDetalle(
            Long bolsaId) {

        ProveedorBolsaHoras bolsa = buscarBolsa(bolsaId);

        return new ProveedorResponses.DetalleBolsa(
                toBolsa(bolsa),
                construirResumen(bolsa),
                tarifas.findByBolsaIdOrderByPerfilAsc(bolsaId)
                        .stream().map(this::toTarifa).toList(),
                ejecuciones.findByBolsaIdOrderByFechaEjecucionDesc(bolsaId)
                        .stream().map(this::toEjecucion).toList()
        );
    }

    private ProveedorResponses.ResumenBolsa construirResumen(
            ProveedorBolsaHoras bolsa) {

        BigDecimal registradas =
                ejecuciones.sumarHorasEjecutadas(bolsa.getId());

        BigDecimal iniciales = bolsa.getHorasEjecutadasIniciales();
        BigDecimal contratadas = bolsa.getHorasContratadas();

        BigDecimal total = iniciales.add(registradas);
        BigDecimal disponibles = contratadas.subtract(total);

        BigDecimal porcentaje = contratadas.signum() > 0
                ? total.multiply(BigDecimal.valueOf(100))
                    .divide(contratadas, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new ProveedorResponses.ResumenBolsa(
                bolsa.getId(),
                contratadas,
                iniciales,
                registradas,
                total,
                disponibles,
                porcentaje,
                ejecuciones.sumarValorEjecutado(bolsa.getId())
        );
    }

    private BigDecimal calcularDisponibles(
            ProveedorBolsaHoras bolsa) {

        return bolsa.getHorasContratadas()
                .subtract(bolsa.getHorasEjecutadasIniciales())
                .subtract(
                        ejecuciones.sumarHorasEjecutadas(bolsa.getId()));
    }

    // =============================================
    // VALIDACIONES Y BÚSQUEDAS
    // =============================================

    private Proveedor buscarProveedor(Long id) {
        if (id == null) {
            throw error(HttpStatus.BAD_REQUEST,
                    "Proveedor requerido");
        }

        return proveedores.findById(id)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "Proveedor inexistente"));
    }

    private ProveedorBolsaHoras buscarBolsa(Long id) {
        if (id == null) {
            throw error(HttpStatus.BAD_REQUEST, "Bolsa requerida");
        }

        return bolsas.findById(id)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "Bolsa inexistente"));
    }

    private ProveedorBolsaHoras bloquearBolsa(Long id) {
        if (id == null) {
            throw error(HttpStatus.BAD_REQUEST, "Bolsa requerida");
        }

        ProveedorBolsaHoras bolsa = entityManager.find(
                ProveedorBolsaHoras.class,
                id,
                LockModeType.PESSIMISTIC_WRITE);

        if (bolsa == null) {
            throw error(HttpStatus.NOT_FOUND,
                    "Bolsa inexistente");
        }

        return bolsa;
    }

    private ProveedorBolsaTarifa buscarTarifa(Long id) {
        if (id == null) {
            throw error(HttpStatus.BAD_REQUEST, "Tarifa requerida");
        }

        return tarifas.findById(id)
                .orElseThrow(() -> error(
                        HttpStatus.NOT_FOUND,
                        "Tarifa inexistente"));
    }

    private void validarReferencia(String tabla, Long id) {
        if (id == null) {
            throw error(HttpStatus.BAD_REQUEST,
                    "Referencia requerida: " + tabla);
        }

        // Los nombres de tabla son constantes internas,
        // nunca valores suministrados por el usuario.
        if (!List.of(
                "catalogo_valor",
                "organizacion_direccion",
                "organizacion_equipo",
                "iniciativas").contains(tabla)) {
            throw new IllegalArgumentException("Tabla no permitida");
        }

        String sql = "SELECT COUNT(*) FROM sch_qa_backloghub."
                + tabla + " WHERE id = :id";

        Number cantidad = (Number) entityManager
                .createNativeQuery(sql)
                .setParameter("id", id)
                .getSingleResult();

        if (cantidad.longValue() == 0) {
            throw error(HttpStatus.BAD_REQUEST,
                    "No existe el registro " + id + " en " + tabla);
        }
    }

    private String requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw error(HttpStatus.BAD_REQUEST,
                    campo + " es obligatorio");
        }
        return valor.trim();
    }

    private void positivo(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() <= 0) {
            throw error(HttpStatus.BAD_REQUEST,
                    campo + " debe ser mayor que cero");
        }
    }

    private void noNegativo(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() < 0) {
            throw error(HttpStatus.BAD_REQUEST,
                    campo + " debe ser mayor o igual a cero");
        }
    }

    private ResponseStatusException error(
            HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }

    // =============================================
    // CONVERSIÓN A DTO
    // =============================================

    private ProveedorResponses.Bolsa toBolsa(
            ProveedorBolsaHoras b) {

        Proveedor p = buscarProveedor(b.getProveedorId());

        return new ProveedorResponses.Bolsa(
                b.getId(),
                b.getProveedorId(),
                p.getNombre(),
                b.getServicioCatalogoValorId(),
                null,
                b.getDireccionId(),
                null,
                b.getEquipoId(),
                null,
                b.getNumeroContrato(),
                b.getFechaInicio(),
                b.getFechaFin(),
                b.getHorasContratadas(),
                b.getHorasEjecutadasIniciales(),
                b.getTipoTarifa(),
                b.getTarifaHora(),
                b.getActiva(),
                b.getFechaCreacion(),
                b.getFechaActualizacion()
        );
    }

    private ProveedorResponses.Tarifa toTarifa(
            ProveedorBolsaTarifa t) {

        return new ProveedorResponses.Tarifa(
                t.getId(),
                t.getBolsaId(),
                t.getPerfil(),
                t.getTarifaHora(),
                t.getActivo(),
                t.getFechaCreacion(),
                t.getFechaActualizacion()
        );
    }

    private ProveedorResponses.Ejecucion toEjecucion(
            ProveedorBolsaEjecucion e) {

        String perfil = null;

        if (e.getTarifaPerfilId() != null) {
            perfil = buscarTarifa(e.getTarifaPerfilId()).getPerfil();
        }

        return new ProveedorResponses.Ejecucion(
                e.getId(),
                e.getBolsaId(),
                e.getIniciativaId(),
                null,
                e.getTarifaPerfilId(),
                perfil,
                e.getFechaEjecucion(),
                e.getHorasEjecutadas(),
                e.getTarifaHoraAplicada(),
                e.getValorEjecutado(),
                e.getObservacion(),
                e.getRegistradoPor(),
                e.getFechaCreacion()
        );
    }
}
