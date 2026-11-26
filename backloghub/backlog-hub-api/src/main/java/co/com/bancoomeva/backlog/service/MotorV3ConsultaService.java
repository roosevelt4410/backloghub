package co.com.bancoomeva.backlog.service;

import java.util.*;
import java.math.BigDecimal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@Transactional(readOnly = true)
public class MotorV3ConsultaService {
    private final JdbcTemplate jdbc;
    private static final String S = "sch_qa_backloghub.";
    private static final Set<String> CLASIFICACIONES = Set.of("EVOLUTIVO", "PROYECTO", "RECLAMACION", "REGULATORIO", "ADMINISTRATIVO", "TECNICO", "MANTENIMIENTO");
    public MotorV3ConsultaService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public Map<String,Object> vigente() {
        var rows = jdbc.queryForList("SELECT id,nombre,fecha_vigencia,estado FROM " + S + "demanda_matriz_version WHERE estado='VIGENTE'");
        if (rows.size()!=1) throw new ResponseStatusException(HttpStatus.CONFLICT,"Debe existir exactamente una matriz vigente");
        return rows.get(0);
    }

    public Map<String,Object> actividades(String clasificacion, String tamano, Integer fase) {
        String c = clasificacion.trim().toUpperCase(Locale.ROOT);
        String t = tamano.trim().toUpperCase(Locale.ROOT);
        if (!CLASIFICACIONES.contains(c) || !Set.of("S","M","L","XL").contains(t) || (fase!=null && (fase<1 || fase>7)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Clasificación, tamaño o fase inválidos");
        var version = vigente();
        long id = ((Number)version.get("id")).longValue();
        var actividades = jdbc.queryForList("SELECT * FROM " + S + "demanda_matriz_actividad WHERE version_id=? AND clasificacion=? AND activo=true" + (fase==null?"":" AND fase=?") + " ORDER BY fase,split_part(codigo,'.',2)::integer", fase==null?new Object[]{id,c}:new Object[]{id,c,fase});
        var participaciones = jdbc.queryForList("SELECT p.*,h.horas FROM " + S + "demanda_matriz_participacion p JOIN " + S + "demanda_matriz_horas h ON h.participacion_id=p.id JOIN " + S + "demanda_matriz_actividad a ON a.id=p.configuracion_id WHERE a.version_id=? AND a.clasificacion=? AND h.tamano=? ORDER BY p.id",id,c,t);
        var dependencias = jdbc.queryForList("SELECT d.configuracion_id,b.codigo AS predecesora,d.tipo FROM " + S + "demanda_matriz_dependencia d JOIN " + S + "demanda_matriz_actividad a ON a.id=d.configuracion_id JOIN " + S + "demanda_matriz_actividad b ON b.id=d.predecesora_id WHERE a.version_id=? AND a.clasificacion=? ORDER BY b.fase,split_part(b.codigo,'.',2)::integer",id,c);
        var notificaciones = jdbc.queryForList("SELECT n.* FROM " + S + "demanda_matriz_notificacion n JOIN " + S + "demanda_matriz_actividad a ON a.id=n.configuracion_id WHERE a.version_id=? AND a.clasificacion=? ORDER BY n.evento,n.rol_destino,n.canal",id,c);
        BigDecimal total=BigDecimal.ZERO;
        for(var a:actividades) {
            Object aid=a.get("id");
            var ps=participaciones.stream().filter(p->Objects.equals(aid,p.get("configuracion_id"))).toList();
            BigDecimal horas=ps.stream().map(p->(BigDecimal)p.get("horas")).reduce(BigDecimal.ZERO,BigDecimal::add);
            a.put("participaciones",ps);
            a.put("dependencias",dependencias.stream().filter(p->Objects.equals(aid,p.get("configuracion_id"))).toList());
            a.put("notificaciones",notificaciones.stream().filter(p->Objects.equals(aid,p.get("configuracion_id"))).toList());
            a.put("horas_estimadas",horas);
            total=total.add(horas);
        }
        return Map.of("version",version,"clasificacion",c,"tamano",t,"total_actividades",actividades.size(),"horas_estimadas",total,"actividades",actividades);
    }
}
