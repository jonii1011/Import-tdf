package Gestor.import_tdf.dto;

import Gestor.import_tdf.enums.MetodoPago;
import Gestor.import_tdf.enums.Moneda;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@AllArgsConstructor
public class VentaResumenDTO {

    private Long id;

    private LocalDate fecha;

    private PersonaResumenDTO cliente;

    private PersonaResumenDTO vendedor;

    private List<PagoResumenDTO> pagos;

    private BigDecimal totalVentaPesos;

    private BigDecimal gananciaTotalPesos;

    private String observacion;

    private BigDecimal rentabilidadPorcentaje;

    @Getter
    @AllArgsConstructor
    public static class PersonaResumenDTO {

        private Long id;

        private String nombre;

        private String apellido;
    }

    @Getter
    @AllArgsConstructor
    public static class PagoResumenDTO {

        private Long id;

        private MetodoPago metodoPago;

        private Moneda moneda;

        private BigDecimal monto;
    }
}
