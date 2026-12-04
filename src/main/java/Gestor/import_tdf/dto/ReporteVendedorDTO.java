package Gestor.import_tdf.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
public class ReporteVendedorDTO {

    private Long vendedorId;

    private String vendedorNombre;

    private Long cantidadVentas;

    private Long productosVendidos;

    private BigDecimal ingresosTotales;

    private BigDecimal gananciaBruta;

    private BigDecimal gastosAsignados;

    private BigDecimal gananciaNeta;

    private BigDecimal capitalInvertidoStock;

    private List<ReporteProductoVendedorDTO> productos;
}
