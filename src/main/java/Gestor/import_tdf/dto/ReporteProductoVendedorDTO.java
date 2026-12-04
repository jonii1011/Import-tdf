package Gestor.import_tdf.dto;

import Gestor.import_tdf.enums.VarianteProducto;
import Gestor.import_tdf.enums.TipoAccesorio;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ReporteProductoVendedorDTO {

    private String nombre;
    private String modelo;
    private VarianteProducto variante;
    private String capacidad;
    private TipoAccesorio tipoAccesorio;
    private LocalDate fechaVenta;
    private Long cantidad;
    private BigDecimal ingresosBrutos;
    private BigDecimal ganancia;
}
