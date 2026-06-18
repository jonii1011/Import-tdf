package Gestor.import_tdf.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DolarApiResponse {

    private String moneda;

    private String casa;

    private String nombre;

    private BigDecimal compra;

    private BigDecimal venta;

    private String fechaActualizacion;
}
