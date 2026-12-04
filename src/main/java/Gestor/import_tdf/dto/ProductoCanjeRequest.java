package Gestor.import_tdf.dto;

import Gestor.import_tdf.enums.CategoriaProducto;
import Gestor.import_tdf.enums.VarianteProducto;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductoCanjeRequest {

    private String nombre;
    private CategoriaProducto categoria;
    private String marca;
    private String modelo;
    private VarianteProducto varianteProducto;
    private String capacidad;
    private String color;
    private Integer condicionBateria;

    private BigDecimal valorTomadoPesos;
    private BigDecimal precioVentaEstimadoPesos;

    private String observacion;
}
