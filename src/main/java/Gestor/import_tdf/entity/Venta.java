package Gestor.import_tdf.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate fecha;

    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "vendedor_id")
    private Vendedor vendedor;

    private BigDecimal cotizacionDolar;

    private BigDecimal totalVentaPesos;

    private BigDecimal gananciaTotalPesos;

    private Boolean ventaAPedido;

    private String observacion;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleVenta> detalles = new ArrayList<>();

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductoCanje> productosCanje = new ArrayList<>();

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PagoVenta> pagos = new ArrayList<>();

    public BigDecimal getRentabilidadPorcentaje() {
        if (Boolean.TRUE.equals(ventaAPedido) || totalVentaPesos == null || gananciaTotalPesos == null) return null;
        BigDecimal costo = totalVentaPesos.subtract(gananciaTotalPesos);
        if (costo.signum() <= 0) return null;
        return gananciaTotalPesos.multiply(BigDecimal.valueOf(100))
                .divide(costo, 2, java.math.RoundingMode.HALF_UP);
    }
}
