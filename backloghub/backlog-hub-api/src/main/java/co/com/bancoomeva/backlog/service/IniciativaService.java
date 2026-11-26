package co.com.bancoomeva.backlog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;


import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.transaction.annotation.Transactional;



@Service
public class IniciativaService implements IIniciativaService {
	
	private final AsignacionTalentoService asignacionTalentoService;

    private final IniciativaRepository iniciativaRepository;

    public IniciativaService(
            IniciativaRepository iniciativaRepository,
            AsignacionTalentoService asignacionTalentoService
    ) {
        this.iniciativaRepository = iniciativaRepository;
        this.asignacionTalentoService = asignacionTalentoService;
    }

    // =========================================================
    // LISTAR
    // =========================================================

    @Override
    public List<Iniciativa> listar() {
        return iniciativaRepository.findAll();
    }

    // =========================================================
    // BUSCAR POR ID
    // =========================================================

    @Override
    public Iniciativa buscarPorId(Long id) {

        return iniciativaRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró la iniciativa con id " + id
                        )
                );
    }

    // =========================================================
    // BUSCAR POR NÚMERO
    // =========================================================

    @Override
    public Iniciativa buscarPorNumero(Integer numero) {

        return iniciativaRepository
                .findByNumero(numero)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró la iniciativa número " + numero
                        )
                );
    }

    // =========================================================
    // CREAR
    // =========================================================

 // =========================================================
 // CREAR INICIATIVA
 // =========================================================

 @Override
 @Transactional
 public Iniciativa crear(Iniciativa iniciativa) {

     // =====================================================
     // VALIDAR NÚMERO INTERNO
     // =====================================================

     if (
         iniciativa.getNumero() != null
         && iniciativaRepository.existsByNumero(
             iniciativa.getNumero()
         )
     ) {
         throw new RuntimeException(
             "Ya existe una iniciativa con el número "
             + iniciativa.getNumero()
         );
     }

     // =====================================================
     // NUEVO REGISTRO
     // =====================================================

     iniciativa.setId(null);

     // =====================================================
     // GENERAR WO AUTOMÁTICAMENTE
     // =====================================================

     Long consecutivo =
         iniciativaRepository.obtenerSiguienteConsecutivoWo();

     String woGenerada = String.format(
         "WO%013d",
         consecutivo
     );

     iniciativa.setWo(woGenerada);
     
     System.out.println(
    		    ">>> BACKLOG HUB - WO GENERADA: " + iniciativa.getWo()
    		);

     // =====================================================
     // FECHA DE SOLICITUD AUTOMÁTICA
     // =====================================================

     iniciativa.setFechaSolicitud(
         LocalDate.now(
             ZoneId.of("America/Bogota")
         )
     );

     // =====================================================
     // GUARDAR INICIATIVA
     // =====================================================

     Iniciativa creada =
         iniciativaRepository.save(iniciativa);
     System.out.println(
    		    ">>> BACKLOG HUB - WO GUARDADA: " + creada.getWo()
    		);
     // =====================================================
     // SINCRONIZAR ASIGNACIÓN DE TALENTO
     // =====================================================

     asignacionTalentoService
         .sincronizarIniciativa(creada);

     return creada;
 }
    // =========================================================
    // CREAR SOLICITUD DE DEMANDA SIN WO
    // No consume el consecutivo de la secuencia de WO.
    // El flujo de demanda se registra desde SolicitudDemandaService.
    // =========================================================

    @Transactional
    public Iniciativa crearSolicitudDemanda(Iniciativa iniciativa) {
        if (iniciativa == null) {
            throw new IllegalArgumentException("La iniciativa es obligatoria");
        }

        if (iniciativa.getNumero() != null
                && iniciativaRepository.existsByNumero(iniciativa.getNumero())) {
            throw new IllegalArgumentException(
                    "Ya existe una iniciativa con el número " + iniciativa.getNumero());
        }

        iniciativa.setId(null);
        iniciativa.setWo(null);
        iniciativa.setFechaSolicitud(
                LocalDate.now(ZoneId.of("America/Bogota")));

        // No invocar sincronizarIniciativa aquí: su comportamiento ante
        // WO nula debe validarse antes de habilitar esa sincronización.
        return iniciativaRepository.save(iniciativa);
    }

    // =========================================================
    // ACTUALIZAR
    // =========================================================

    @Override
    public Iniciativa actualizar(
            Long id,
            Iniciativa datos
    ) {

        Iniciativa actual = buscarPorId(id);

        // =====================================================
        // IDENTIFICACIÓN INTERNA
        // =====================================================

        actual.setNumero(
                datos.getNumero()
        );

        // =====================================================
        // ESTRUCTURA OFICIAL DEL BACKLOG
        // =====================================================

        // 1. Frente
        actual.setFrente(
                datos.getFrente()
        );

        // 2. Clasificación
        actual.setClasificacion(
                datos.getClasificacion()
        );

        // 3. Épica / Padre
        actual.setEpicaPadre(
                datos.getEpicaPadre()
        );

        // 4. Proceso
        actual.setProceso(
                datos.getProceso()
        );

        // 5. Área solicitante
        actual.setAreaSolicitante(
                datos.getAreaSolicitante()
        );



        // 7. Usuario solicitante
        actual.setUsuarioSolicitante(
                datos.getUsuarioSolicitante()
        );

        // 8. Aplicativo
        actual.setAplicativo(
                datos.getAplicativo()
        );

   
    

        // 10. Nombre WO
        actual.setNombreWo(
                datos.getNombreWo()
        );

        // 11. Descripción WO
        actual.setDescripcionWo(
                datos.getDescripcionWo()
        );

        // 12. Tamaño
        actual.setTamano(
                datos.getTamano()
        );

        // 13. Estado
        actual.setEstado(
                datos.getEstado()
        );

        // 14. Tiempo estimado
        actual.setTiempoEstimado(
                datos.getTiempoEstimado()
        );

        // 15. Prioridad Backlog
        actual.setPrioridadBacklog(
                datos.getPrioridadBacklog()
        );

        // 16. Sprint
        actual.setSprint(
                datos.getSprint()
        );

        // 17. Project Lead
        actual.setProjectLead(
                datos.getProjectLead()
        );

        // 18. Experto Técnico
        actual.setExpertoTecnico(
                datos.getExpertoTecnico()
        );

        // 19. Ingeniero Soluciones
        actual.setIngenieroSoluciones(
                datos.getIngenieroSoluciones()
        );

        // 20. Ingeniero Requerimientos
        actual.setIngenieroRequerimientos(
                datos.getIngenieroRequerimientos()
        );

        // 21. Aliado Desarrollo
        actual.setAliadoDesarrollo(
                datos.getAliadoDesarrollo()
        );

        // 22. Aliado Calidad
        actual.setAliadoCalidad(
                datos.getAliadoCalidad()
        );

        // =====================================================
        // CAMPOS ANTERIORES
        // =====================================================
        //
        // Se conservan temporalmente para no romper:
        // - datos existentes
        // - DataLoader
        // - frontend actual
        // - otras funcionalidades ya construidas
        //
        // Más adelante decidiremos cuáles migramos y cuáles
        // eliminamos definitivamente.
        // =====================================================

        actual.setTipo(
                datos.getTipo()
        );

        actual.setTema(
                datos.getTema()
        );

        actual.setOrdenTrabajo(
                datos.getOrdenTrabajo()
        );

        actual.setPrioridadNegocio(
                datos.getPrioridadNegocio()
        );

        actual.setAreaImpacto(
                datos.getAreaImpacto()
        );

        actual.setResumenNecesidad(
                datos.getResumenNecesidad()
        );

        actual.setExpertoFuncional(
                datos.getExpertoFuncional()
        );

        actual.setIngenieroRqm(
                datos.getIngenieroRqm()
        );

        actual.setObservaciones(
                datos.getObservaciones()
        );

        actual.setPrioridadTecnica(
                datos.getPrioridadTecnica()
        );

        actual.setAliado(
                datos.getAliado()
        );

        actual.setCasaQa(
                datos.getCasaQa()
        );

        actual.setCostoDesarrollo(
                datos.getCostoDesarrollo()
        );

        actual.setCostoPruebas(
                datos.getCostoPruebas()
        );

        Iniciativa actualizada =
                iniciativaRepository.save(actual);

        asignacionTalentoService
                .sincronizarIniciativa(actualizada);

        return actualizada;
    }

    // =========================================================
    // ELIMINAR
    // =========================================================

    @Override
    public void eliminar(Long id) {

        Iniciativa iniciativa =
                buscarPorId(id);

        iniciativaRepository.delete(
                iniciativa
        );
    }
}