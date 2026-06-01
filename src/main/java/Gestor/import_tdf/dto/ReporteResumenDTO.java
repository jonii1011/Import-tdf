package Gestor.import_tdf.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ReporteResumenDTO {

    private BigDecimal ingresosTotales;

    private BigDecimal gananciaBruta;

    private BigDecimal gastosTotales;

    private BigDecimal gananciaReal;
}
