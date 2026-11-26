package co.com.bancoomeva.backlog.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import co.com.bancoomeva.backlog.dto.planificacion.PlanificacionRequests;

@Service
public class PlanificacionCicloService {
    private static final String SCHEMA = "sch_qa_backloghub.";
    private final NamedParameterJdbcTemplate jdbc;

    public PlanificacionCicloService(NamedParameterJdbcTemplate jdbc) { this.jdbc = jdbc; }

    private String tabla(String tipo) {
        return switch (tipo) {
            case "sprint" -> SCHEMA + "planificacion_ciclo_sprint";
            case "wo" -> SCHEMA + "planificacion_ciclo_wo";
            case "ausencia" -> SCHEMA + "planificacion_ciclo_ausencia";
            default -> throw new IllegalArgumentException("Tipo de registro no soportado");
        };
    }

    private MapSqlParameterSource p(Object... pares) {
        MapSqlParameterSource params = new MapSqlParameterSource();
        for (int i = 0; i < pares.length; i += 2) params.addValue((String) pares[i], pares[i + 1]);
        return params;
    }

    private List<Map<String, Object>> consultar(String sql, MapSqlParameterSource params) {
        return jdbc.queryForList(sql, params);
    }

    private Map<String, Object> unico(String sql, MapSqlParameterSource params, String mensaje) {
        List<Map<String, Object>> resultados = consultar(sql, params);
        if (resultados.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, mensaje);
        return resultados.get(0);
    }

    private Long insertar(String sql, MapSqlParameterSource params) {
        Long id = jdbc.queryForObject(sql + " RETURNING id", params, Long.class);
        if (id == null) throw new IllegalStateException("No se obtuvo el identificador del registro");
        return id;
    }

    private void validarFechas(LocalDate inicio, LocalDate fin) {
        if (fin.isBefore(inicio)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fecha final debe ser igual o posterior a la inicial");
    }

    private LocalDate fecha(Object value) {
        if (value instanceof LocalDate localDate) return localDate;
        if (value instanceof java.sql.Date sqlDate) return sqlDate.toLocalDate();
        throw new IllegalStateException("Formato de fecha inesperado: " + value);
    }

    private void validarDentroDelCiclo(Long cicloId, LocalDate inicio, LocalDate fin) {
        validarFechas(inicio, fin);
        Map<String, Object> ciclo = obtener(cicloId);
        LocalDate cicloInicio = fecha(ciclo.get("fecha_inicio"));
        LocalDate cicloFin = fecha(ciclo.get("fecha_fin"));
        if (inicio.isBefore(cicloInicio) || fin.isAfter(cicloFin))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las fechas deben estar dentro del ciclo");
    }

    public List<Map<String, Object>> listar() {
        return consultar("SELECT * FROM " + SCHEMA + "planificacion_ciclo ORDER BY fecha_inicio DESC, id DESC", p());
    }

    public Map<String, Object> obtener(Long id) {
        return unico("SELECT * FROM " + SCHEMA + "planificacion_ciclo WHERE id = :id", p("id", id), "Ciclo no encontrado");
    }

    @Transactional
    public Map<String, Object> guardarCiclo(Long id, PlanificacionRequests.Ciclo r) {
        validarFechas(r.fechaInicio(), r.fechaFin());
        MapSqlParameterSource params = p("id", id, "codigo", r.codigo().trim(), "nombre", r.nombre().trim(),
            "inicio", r.fechaInicio(), "fin", r.fechaFin(), "reserva", r.porcentajeReserva(),
            "horasDia", r.horasProductivasDia(), "estado", r.estado(), "observacion", r.observacion(), "creadoPor", r.creadoPor());
        if (id == null) {
            id = insertar("INSERT INTO " + SCHEMA + "planificacion_ciclo " +
                "(codigo,nombre,fecha_inicio,fecha_fin,porcentaje_reserva,horas_productivas_dia,estado,observacion,creado_por) " +
                "VALUES (:codigo,:nombre,:inicio,:fin,:reserva,:horasDia,:estado,:observacion,:creadoPor)", params);
        } else {
            obtener(id);
            int actualizados = jdbc.update("UPDATE " + SCHEMA + "planificacion_ciclo SET " +
                "codigo=:codigo,nombre=:nombre,fecha_inicio=:inicio,fecha_fin=:fin," +
                "porcentaje_reserva=:reserva,horas_productivas_dia=:horasDia,estado=:estado,observacion=:observacion," +
                "fecha_actualizacion=CURRENT_TIMESTAMP WHERE id=:id", params);
            if (actualizados == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ciclo no encontrado");
        }
        return obtener(id);
    }

    public List<Map<String, Object>> listarHijos(Long cicloId, String tipo) {
        obtener(cicloId);
        return consultar("SELECT * FROM " + tabla(tipo) + " WHERE ciclo_id=:cicloId ORDER BY id DESC", p("cicloId", cicloId));
    }

    private Map<String, Object> obtenerHijo(Long cicloId, Long id, String tipo) {
        return unico("SELECT * FROM " + tabla(tipo) + " WHERE ciclo_id=:cicloId AND id=:id",
            p("cicloId", cicloId, "id", id), "Registro no encontrado en el ciclo");
    }

    @Transactional
    public Map<String, Object> guardarSprint(Long cicloId, Long id, PlanificacionRequests.Sprint r) {
        validarDentroDelCiclo(cicloId, r.fechaInicio(), r.fechaFin());
        if (r.bolsaId() != null) {
            List<Map<String, Object>> bolsas = consultar("SELECT id FROM " + SCHEMA +
                "proveedor_bolsa_horas WHERE id=:bolsa AND proveedor_id=:proveedor",
                p("bolsa", r.bolsaId(), "proveedor", r.proveedorId()));
            if (bolsas.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La bolsa no corresponde al proveedor");
        }
        MapSqlParameterSource params = p("id", id, "cicloId", cicloId, "proveedor", r.proveedorId(),
            "bolsa", r.bolsaId(), "nombre", r.nombre().trim(), "inicio", r.fechaInicio(),
            "fin", r.fechaFin(), "capacidad", r.horasCapacidad(), "comprometidas", r.horasComprometidas(), "estado", r.estado());
        if (id == null) {
            id = insertar("INSERT INTO " + tabla("sprint") +
                " (ciclo_id,proveedor_id,bolsa_id,nombre,fecha_inicio,fecha_fin,horas_capacidad,horas_comprometidas,estado) " +
                "VALUES (:cicloId,:proveedor,:bolsa,:nombre,:inicio,:fin,:capacidad,:comprometidas,:estado)", params);
        } else {
            obtenerHijo(cicloId, id, "sprint");
            jdbc.update("UPDATE " + tabla("sprint") + " SET proveedor_id=:proveedor,bolsa_id=:bolsa," +
                "nombre=:nombre,fecha_inicio=:inicio,fecha_fin=:fin,horas_capacidad=:capacidad," +
                "horas_comprometidas=:comprometidas,estado=:estado,fecha_actualizacion=CURRENT_TIMESTAMP " +
                "WHERE id=:id AND ciclo_id=:cicloId", params);
        }
        return obtenerHijo(cicloId, id, "sprint");
    }

    @Transactional
    public Map<String, Object> guardarWo(Long cicloId, Long id, PlanificacionRequests.Wo r) {
        obtener(cicloId);
        if (r.sprintId() != null) obtenerHijo(cicloId, r.sprintId(), "sprint");
        MapSqlParameterSource params = p("id", id, "cicloId", cicloId, "iniciativa", r.iniciativaId(),
            "sprint", r.sprintId(), "horas", r.horasEstimadas(), "observacion", r.observacion());
        if (id == null) {
            id = insertar("INSERT INTO " + tabla("wo") +
                " (ciclo_id,iniciativa_id,sprint_id,horas_estimadas,observacion) " +
                "VALUES (:cicloId,:iniciativa,:sprint,:horas,:observacion)", params);
        } else {
            obtenerHijo(cicloId, id, "wo");
            jdbc.update("UPDATE " + tabla("wo") + " SET iniciativa_id=:iniciativa,sprint_id=:sprint," +
                "horas_estimadas=:horas,observacion=:observacion WHERE id=:id AND ciclo_id=:cicloId", params);
        }
        return obtenerHijo(cicloId, id, "wo");
    }

    @Transactional
    public Map<String, Object> guardarAusencia(Long cicloId, Long id, PlanificacionRequests.Ausencia r) {
        validarDentroDelCiclo(cicloId, r.fechaInicio(), r.fechaFin());
        MapSqlParameterSource params = p("id", id, "cicloId", cicloId, "talento", r.talentoId(),
            "tipo", r.tipo().trim(), "inicio", r.fechaInicio(), "fin", r.fechaFin(),
            "horas", r.horasAusencia(), "observacion", r.observacion());
        if (id == null) {
            id = insertar("INSERT INTO " + tabla("ausencia") +
                " (ciclo_id,talento_id,tipo,fecha_inicio,fecha_fin,horas_ausencia,observacion) " +
                "VALUES (:cicloId,:talento,:tipo,:inicio,:fin,:horas,:observacion)", params);
        } else {
            obtenerHijo(cicloId, id, "ausencia");
            jdbc.update("UPDATE " + tabla("ausencia") + " SET talento_id=:talento,tipo=:tipo," +
                "fecha_inicio=:inicio,fecha_fin=:fin,horas_ausencia=:horas,observacion=:observacion " +
                "WHERE id=:id AND ciclo_id=:cicloId", params);
        }
        return obtenerHijo(cicloId, id, "ausencia");
    }

    @Transactional
    public void eliminarHijo(Long cicloId, Long id, String tipo) {
        obtenerHijo(cicloId, id, tipo);
        jdbc.update("DELETE FROM " + tabla(tipo) + " WHERE ciclo_id=:cicloId AND id=:id",
            p("cicloId", cicloId, "id", id));
    }
}
