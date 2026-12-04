package Gestor.import_tdf.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class DashboardIphoneDTO {

    private Long cantidadVentas;
    private Long cantidadVendida;
    private BigDecimal ingresosTotales;
    private BigDecimal gananciaTotal;
    private BigDecimal capitalInvertidoStock;
}
