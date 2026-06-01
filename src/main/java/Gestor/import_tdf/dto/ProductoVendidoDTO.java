package Gestor.import_tdf.dto;

import Gestor.import_tdf.enums.EstadoProducto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductoVendidoDTO {

    private Long productoId;

    private String nombreProducto;

    private String modelo;

    private String capacidad;

    private EstadoProducto estadoProducto;

    private Long cantidadVendida;
}
