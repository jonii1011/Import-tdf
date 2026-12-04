package Gestor.import_tdf.dto;

import Gestor.import_tdf.enums.TipoAccesorio;
import Gestor.import_tdf.enums.VarianteProducto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductoVendidoDTO {

    private Long productoId;

    private String nombreProducto;

    private String modelo;

    private VarianteProducto varianteProducto;

    private String capacidad;

    private TipoAccesorio tipoAccesorio;

    private Long cantidadVendida;
}
