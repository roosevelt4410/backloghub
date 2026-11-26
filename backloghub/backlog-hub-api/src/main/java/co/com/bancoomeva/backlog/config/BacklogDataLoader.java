
package co.com.bancoomeva.backlog.config;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import co.com.bancoomeva.backlog.model.Iniciativa;
import co.com.bancoomeva.backlog.repository.IniciativaRepository;


@Component
@ConditionalOnProperty(
    name = "backlog.dataloader.enabled",
    havingValue = "true"
)
public class BacklogDataLoader implements CommandLineRunner {

    private final IniciativaRepository iniciativaRepository;

    public BacklogDataLoader(
            IniciativaRepository iniciativaRepository
    ) {
        this.iniciativaRepository = iniciativaRepository;
    }


    // =========================================================
    // EJECUCIÓN
    // =========================================================

    @Override
    public void run(String... args) throws Exception {

        long registrosActuales =
                iniciativaRepository.count();

        if (registrosActuales > 0) {

            System.out.println(
                "Backlog Hub: la base ya contiene "
                + registrosActuales
                + " iniciativas. No se ejecutará la carga inicial."
            );

            return;
        }


        System.out.println(
            "Backlog Hub: iniciando carga inicial..."
        );


        ObjectMapper objectMapper =
                new ObjectMapper();


        ClassPathResource resource =
                new ClassPathResource(
                    "backlog-data.json"
                );


        List<Iniciativa> iniciativas =
                new ArrayList<>();


        try (
            InputStream inputStream =
                resource.getInputStream()
        ) {

            JsonNode root =
                    objectMapper.readTree(
                        inputStream
                    );


            if (!root.isArray()) {

                throw new IllegalStateException(
                    "El archivo backlog-data.json "
                    + "debe contener un arreglo JSON."
                );
            }


            for (JsonNode node : root) {

                Iniciativa iniciativa =
                        construirIniciativa(node);

                iniciativas.add(
                    iniciativa
                );
            }
        }


        iniciativaRepository.saveAll(
            iniciativas
        );


        System.out.println(
            "=============================================="
        );

        System.out.println(
            "Backlog Hub: carga inicial completada."
        );

        System.out.println(
            "Registros cargados: "
            + iniciativas.size()
        );

        System.out.println(
            "=============================================="
        );
    }


    // =========================================================
    // CONSTRUCCIÓN DE INICIATIVA
    // =========================================================

    private Iniciativa construirIniciativa(
            JsonNode node
    ) {

        Iniciativa iniciativa =
                new Iniciativa();


        // =====================================================
        // IDENTIFICACIÓN
        // =====================================================

        iniciativa.setNumero(
            getInteger(
                node,
                "numero"
            )
        );


        // =====================================================
        // ESTRUCTURA OFICIAL
        // =====================================================

        iniciativa.setFrente(
            getString(
                node,
                "frente"
            )
        );


        iniciativa.setClasificacion(
            getString(
                node,
                "clasificacion"
            )
        );


        iniciativa.setEpicaPadre(
            getString(
                node,
                "epicaPadre"
            )
        );


        iniciativa.setProceso(
            getString(
                node,
                "proceso"
            )
        );


        iniciativa.setAreaSolicitante(
            getString(
                node,
                "areaSolicitante"
            )
        );


        iniciativa.setFechaSolicitud(
            parseFecha(
                getString(
                    node,
                    "fechaSolicitud"
                )
            )
        );


        iniciativa.setUsuarioSolicitante(
            getString(
                node,
                "usuarioSolicitante"
            )
        );


        iniciativa.setAplicativo(
            getString(
                node,
                "aplicativo"
            )
        );


        iniciativa.setWo(
            getString(
                node,
                "wo"
            )
        );


        iniciativa.setNombreWo(
            getString(
                node,
                "nombreWo"
            )
        );


        iniciativa.setDescripcionWo(
            getString(
                node,
                "descripcionWo"
            )
        );


        iniciativa.setTamano(
            getString(
                node,
                "tamano"
            )
        );


        iniciativa.setEstado(
            getString(
                node,
                "estado"
            )
        );


        iniciativa.setTiempoEstimado(
            getBigDecimal(
                node,
                "tiempoEstimado"
            )
        );


        iniciativa.setPrioridadBacklog(
            getInteger(
                node,
                "prioridadBacklog"
            )
        );


        iniciativa.setSprint(
            getString(
                node,
                "sprint"
            )
        );


        iniciativa.setProjectLead(
            getString(
                node,
                "projectLead"
            )
        );


        iniciativa.setExpertoTecnico(
            getString(
                node,
                "expertoTecnico"
            )
        );


        iniciativa.setIngenieroSoluciones(
            getString(
                node,
                "ingenieroSoluciones"
            )
        );


        iniciativa.setIngenieroRequerimientos(
            getString(
                node,
                "ingenieroRequerimientos"
            )
        );


        iniciativa.setAliadoDesarrollo(
            getString(
                node,
                "aliadoDesarrollo"
            )
        );


        iniciativa.setAliadoCalidad(
            getString(
                node,
                "aliadoCalidad"
            )
        );


        // =====================================================
        // CAMPOS DE COMPATIBILIDAD
        // =====================================================
        //
        // Se mantienen porque Dashboard, Backlog, Kanban,
        // Sprint Planning u otras pantallas todavía pueden
        // utilizarlos.
        // =====================================================


        iniciativa.setTipo(
            getString(
                node,
                "tipo"
            )
        );


        iniciativa.setTema(
            getString(
                node,
                "tema"
            )
        );


        iniciativa.setOrdenTrabajo(
            getString(
                node,
                "ordenTrabajo"
            )
        );


        iniciativa.setPrioridadNegocio(
            getInteger(
                node,
                "prioridadNegocio"
            )
        );


        iniciativa.setAreaImpacto(
            getString(
                node,
                "areaImpacto"
            )
        );


        iniciativa.setResumenNecesidad(
            getString(
                node,
                "resumenNecesidad"
            )
        );


        iniciativa.setExpertoFuncional(
            getString(
                node,
                "expertoFuncional"
            )
        );


        iniciativa.setIngenieroRqm(
            getString(
                node,
                "ingenieroRqm"
            )
        );


        iniciativa.setObservaciones(
            getString(
                node,
                "observaciones"
            )
        );


        iniciativa.setPrioridadTecnica(
            getString(
                node,
                "prioridadTecnica"
            )
        );


        iniciativa.setAliado(
            getString(
                node,
                "aliado"
            )
        );


        iniciativa.setCasaQa(
            getString(
                node,
                "casaQa"
            )
        );


        iniciativa.setCostoDesarrollo(
            getBigDecimal(
                node,
                "costoDesarrollo"
            )
        );


        iniciativa.setCostoPruebas(
            getBigDecimal(
                node,
                "costoPruebas"
            )
        );


        // =====================================================
        // FALLBACKS DE COMPATIBILIDAD
        // =====================================================
        //
        // Si el JSON nuevo no trae todavía algunos campos
        // anteriores, los derivamos de los campos oficiales.
        // Esto evita romper el frontend actual.
        // =====================================================


        if (isBlank(iniciativa.getTema())) {

            iniciativa.setTema(
                iniciativa.getNombreWo()
            );
        }


        if (isBlank(iniciativa.getOrdenTrabajo())) {

            iniciativa.setOrdenTrabajo(
                iniciativa.getWo()
            );
        }


        if (
            iniciativa.getPrioridadNegocio()
            == null
        ) {

            iniciativa.setPrioridadNegocio(
                iniciativa.getPrioridadBacklog()
            );
        }


        if (isBlank(iniciativa.getResumenNecesidad())) {

            iniciativa.setResumenNecesidad(
                iniciativa.getDescripcionWo()
            );
        }


        if (isBlank(iniciativa.getIngenieroRqm())) {

            iniciativa.setIngenieroRqm(
                iniciativa.getIngenieroRequerimientos()
            );
        }


        if (isBlank(iniciativa.getAliado())) {

            iniciativa.setAliado(
                iniciativa.getAliadoDesarrollo()
            );
        }


        if (isBlank(iniciativa.getCasaQa())) {

            iniciativa.setCasaQa(
                iniciativa.getAliadoCalidad()
            );
        }


        return iniciativa;
    }


    // =========================================================
    // STRING
    // =========================================================

    private String getString(
            JsonNode node,
            String campo
    ) {

        JsonNode valor =
                node.get(campo);


        if (
            valor == null
            || valor.isNull()
        ) {
            return null;
        }


        String texto =
                valor.asText().trim();


        if (
            texto.isBlank()
            || texto.equalsIgnoreCase("null")
        ) {
            return null;
        }


        return texto;
    }


    // =========================================================
    // INTEGER
    // =========================================================

    private Integer getInteger(
            JsonNode node,
            String campo
    ) {

        JsonNode valor =
                node.get(campo);


        if (
            valor == null
            || valor.isNull()
        ) {
            return null;
        }


        if (valor.isNumber()) {
            return valor.asInt();
        }


        String texto =
                valor.asText().trim();


        if (texto.isBlank()) {
            return null;
        }


        try {

            return Integer.valueOf(
                texto
            );

        } catch (
            NumberFormatException exception
        ) {

            System.out.println(
                "Backlog Hub: valor entero no reconocido "
                + campo
                + " = "
                + texto
            );

            return null;
        }
    }


    // =========================================================
    // BIG DECIMAL
    // =========================================================

    private BigDecimal getBigDecimal(
            JsonNode node,
            String campo
    ) {

        JsonNode valor =
                node.get(campo);


        if (
            valor == null
            || valor.isNull()
        ) {
            return null;
        }


        if (valor.isNumber()) {

            return valor.decimalValue();
        }


        String texto =
                valor.asText().trim();


        if (texto.isBlank()) {
            return null;
        }


        try {

            return new BigDecimal(
                texto.replace(",", ".")
            );

        } catch (
            NumberFormatException exception
        ) {

            System.out.println(
                "Backlog Hub: valor decimal no reconocido "
                + campo
                + " = "
                + texto
            );

            return null;
        }
    }


    // =========================================================
    // FECHA
    // =========================================================

    private LocalDate parseFecha(
            String fecha
    ) {

        if (
            fecha == null
            || fecha.isBlank()
        ) {
            return null;
        }


        String valor =
                fecha.trim();


        // yyyy-MM-dd

        try {

            return LocalDate.parse(
                valor,
                DateTimeFormatter.ISO_LOCAL_DATE
            );

        } catch (
            DateTimeParseException ignored
        ) {
        }


        // dd/MM/yyyy

        try {

            return LocalDate.parse(
                valor,
                DateTimeFormatter.ofPattern(
                    "dd/MM/yyyy"
                )
            );

        } catch (
            DateTimeParseException ignored
        ) {
        }


        // dd-MM-yyyy

        try {

            return LocalDate.parse(
                valor,
                DateTimeFormatter.ofPattern(
                    "dd-MM-yyyy"
                )
            );

        } catch (
            DateTimeParseException ignored
        ) {
        }


        System.out.println(
            "Backlog Hub: fecha no reconocida: "
            + valor
        );


        return null;
    }


    // =========================================================
    // UTILIDAD
    // =========================================================

    private boolean isBlank(
            String valor
    ) {

        return valor == null
                || valor.isBlank();
    }
}
