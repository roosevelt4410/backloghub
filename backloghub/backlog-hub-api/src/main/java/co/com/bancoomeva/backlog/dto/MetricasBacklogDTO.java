package co.com.bancoomeva.backlog.dto;

import java.math.BigDecimal;
import java.util.List;

public class MetricasBacklogDTO {

    private String periodo;

    private Integer totalIniciativas;

    private BigDecimal totalHorasBacklog;

    private BigDecimal promedioHorasPorIniciativa;

    private List<MetricaTamanoDTO> porTamano;

    public MetricasBacklogDTO() {
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }

    public Integer getTotalIniciativas() {
        return totalIniciativas;
    }

    public void setTotalIniciativas(
        Integer totalIniciativas
    ) {
        this.totalIniciativas =
            totalIniciativas;
    }

    public BigDecimal getTotalHorasBacklog() {
        return totalHorasBacklog;
    }

    public void setTotalHorasBacklog(
        BigDecimal totalHorasBacklog
    ) {
        this.totalHorasBacklog =
            totalHorasBacklog;
    }

    public BigDecimal getPromedioHorasPorIniciativa() {
        return promedioHorasPorIniciativa;
    }

    public void setPromedioHorasPorIniciativa(
        BigDecimal promedioHorasPorIniciativa
    ) {
        this.promedioHorasPorIniciativa =
            promedioHorasPorIniciativa;
    }

    public List<MetricaTamanoDTO> getPorTamano() {
        return porTamano;
    }

    public void setPorTamano(
        List<MetricaTamanoDTO> porTamano
    ) {
        this.porTamano = porTamano;
    }
}