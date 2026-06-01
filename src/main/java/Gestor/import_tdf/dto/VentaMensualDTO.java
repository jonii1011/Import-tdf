package Gestor.import_tdf.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class VentaMensualDTO {

    private Integer mes;

    private String nombreMes;

    private BigDecimal totalVentas;

    private BigDecimal gananciaTotal;
}
