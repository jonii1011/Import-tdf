package Gestor.import_tdf.dto;

import Gestor.import_tdf.entity.Venta;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class ClienteHistorialDTO {

    private Long cantidadCompras;
    private BigDecimal totalGastado;
    private LocalDate ultimaCompra;
    private List<Venta> ventas;
}
