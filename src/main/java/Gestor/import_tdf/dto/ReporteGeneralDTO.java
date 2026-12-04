package Gestor.import_tdf.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ReporteGeneralDTO {

    private Long cantidadVentas;

    private BigDecimal ingresosTotales;

    private BigDecimal gananciaBruta;

    private BigDecimal gastosTotales;

    private BigDecimal gananciaNeta;

    private BigDecimal capitalInvertidoStock;
}
