package co.com.bancoomeva.backlog.service;

import java.time.*;
import java.util.*;
import java.math.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class MotorV3PlanService {
    private static final String S="sch_qa_backloghub.";
    private final JdbcTemplate jdbc;
    private final MotorV3ConsultaService consulta;
    private final ObjectMapper json;
    public MotorV3PlanService(JdbcTemplate jdbc, MotorV3ConsultaService consulta, ObjectMapper json) {
        this.jdbc=jdbc; this.consulta=consulta; this.json=json;
    }
    public record Solicitud(String clasificacion,String tamano,LocalDate fechaInicio,BigDecimal horasDia) {}
    private ResponseStatusException error(String m) { return new ResponseStatusException(HttpStatus.CONFLICT,m); }
    private boolean habil(LocalDate d, Set<LocalDate> festivos) { return d.getDayOfWeek()!=DayOfWeek.SATURDAY && d.getDayOfWeek()!=DayOfWeek.SUNDAY && !festivos.contains(d); }
    private LocalDate siguiente(LocalDate d,Set<LocalDate> f) { while(!habil(d,f)) d=d.plusDays(1); return d; }
    private LocalDate sumar(LocalDate d,int n,Set<LocalDate> f) { d=siguiente(d,f); while(n-->0) d=siguiente(d.plusDays(1),f); return d; }
    @SuppressWarnings("unchecked")
    @Transactional(readOnly=true)
    public Map<String,Object> simular(Solicitud r) {
        if(r==null || r.clasificacion()==null || r.tamano()==null || r.fechaInicio()==null || r.horasDia()==null || r.horasDia().signum()<=0 || r.horasDia().compareTo(BigDecimal.valueOf(24))>0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Datos de planificación inválidos");
        var matriz=consulta.actividades(r.clasificacion(),r.tamano(),null);
        var filas=(List<Map<String,Object>>)matriz.get("actividades");
        Set<LocalDate> festivos=new HashSet<>(jdbc.query("SELECT fecha FROM "+S+"demanda_festivo",(rs,i)->rs.getObject(1,LocalDate.class)));
        Map<String,Map<String,Object>> pendientes=new LinkedHashMap<>(), calculadas=new LinkedHashMap<>();
        for(var a:filas) if(((Number)a.get("fase")).intValue()>1) pendientes.put((String)a.get("codigo"),a);
        BigDecimal total=BigDecimal.ZERO;
        while(!pendientes.isEmpty()) {
            boolean progreso=false;
            var it=pendientes.entrySet().iterator();
            while(it.hasNext()) {
                var e=it.next(); var a=e.getValue();
                var deps=(List<Map<String,Object>>)a.get("dependencias");
                boolean listo=true; LocalDate inicio=siguiente(r.fechaInicio(),festivos);
                for(var dep:deps) {
                    String codigo=(String)dep.get("predecesora");
                    if(codigo.startsWith("1.")) continue;
                    var p=calculadas.get(codigo);
                    if(p==null) { listo=false; break; }
                    LocalDate limite=siguiente(LocalDate.parse((String)p.get("fecha_fin")).plusDays(1),festivos);
                    if(limite.isAfter(inicio)) inicio=limite;
                }
                if(!listo) continue;
                BigDecimal horas=(BigDecimal)a.get("horas_estimadas");
                int fija=((Number)a.get("duracion_fija_dias")).intValue();
                int dias=fija>0?fija:Math.max(1,horas.divide(r.horasDia(),0,RoundingMode.CEILING).intValueExact());
                var fin=sumar(inicio,dias-1,festivos);
                var salida=new LinkedHashMap<String,Object>(a);
                salida.put("fecha_inicio",inicio.toString()); salida.put("fecha_fin",fin.toString()); salida.put("duracion_dias",dias);
                salida.put("estado","SIN_INICIAR");
                calculadas.put(e.getKey(),salida); total=total.add(horas); it.remove(); progreso=true;
            }
            if(!progreso) throw error("Dependencias cíclicas o ausentes: "+pendientes.keySet());
        }
        if(!calculadas.containsKey("7.1")) throw error("No existe actividad de entrega 7.1");
        var result=new LinkedHashMap<String,Object>();
        result.put("version",matriz.get("version")); result.put("clasificacion",matriz.get("clasificacion")); result.put("tamano",matriz.get("tamano"));
        result.put("fecha_inicio",r.fechaInicio().toString()); result.put("horas_dia",r.horasDia()); result.put("horas_estimadas",total);
        result.put("fecha_compromiso",calculadas.get("7.1").get("fecha_fin")); result.put("actividades",new ArrayList<>(calculadas.values()));
        return result;
    }
    @Transactional
    public Map<String,Object> generar(long id,Solicitud r) {
        var wo=jdbc.queryForList("SELECT id,clasificacion,tamano FROM "+S+"iniciativas WHERE id=? FOR UPDATE",id);
        if(wo.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"WO inexistente");
        if(!jdbc.queryForList("SELECT iniciativa_id FROM "+S+"demanda_plan_v3 WHERE iniciativa_id=?",id).isEmpty()) throw error("La WO ya tiene un plan versionado");
        if(jdbc.queryForObject("SELECT count(*) FROM "+S+"demanda_flujo f JOIN "+S+"demanda_actividad a ON a.flujo_id=f.id WHERE f.iniciativa_id=? AND a.codigo='1.4' AND a.estado='COMPLETADA'",Long.class,id)==0) throw error("Debe completar la actividad 1.4");
        var plan=simular(r);
        if(!normal(wo.get(0).get("clasificacion")).equals(normal(plan.get("clasificacion"))) || !normal(wo.get(0).get("tamano")).equals(normal(plan.get("tamano")))) throw error("Clasificación o tamaño no coincide con la WO");
        try {
            long version=((Number)((Map<?,?>)plan.get("version")).get("id")).longValue();
            jdbc.update("INSERT INTO "+S+"demanda_plan_v3(iniciativa_id,version_id,clasificacion,tamano,fecha_inicio,horas_dia,fecha_compromiso,horas_estimadas,detalle) VALUES (?,?,?,?,?,?,?,?,CAST(? AS jsonb))",id,version,plan.get("clasificacion"),plan.get("tamano"),r.fechaInicio(),r.horasDia(),LocalDate.parse((String)plan.get("fecha_compromiso")),plan.get("horas_estimadas"),json.writeValueAsString(plan));
        } catch(com.fasterxml.jackson.core.JsonProcessingException ex) { throw new IllegalStateException("No se pudo serializar el plan",ex); }
        plan.put("wo_id",id); return plan;
    }
    private String normal(Object x) { return x==null?"":java.text.Normalizer.normalize(x.toString(),java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").trim().toUpperCase(Locale.ROOT).replaceAll("^EVOLUTIVOS$","EVOLUTIVO"); }
    @Transactional(readOnly=true)
    public Map<String,Object> consultar(long id) {
        var rows=jdbc.queryForList("SELECT detalle::text AS detalle FROM "+S+"demanda_plan_v3 WHERE iniciativa_id=?",id);
        if(rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Plan inexistente");
        try { var p=json.readValue((String)rows.get(0).get("detalle"),new com.fasterxml.jackson.core.type.TypeReference<Map<String,Object>>(){}); p.put("wo_id",id); return p; } catch(com.fasterxml.jackson.core.JsonProcessingException ex) { throw new IllegalStateException(ex); }
    }
}
