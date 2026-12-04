package Gestor.import_tdf.entity;

import Gestor.import_tdf.enums.EstadoCompraProveedor;
import Gestor.import_tdf.enums.Moneda;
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
public class CompraProveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate fechaCompra;

    private LocalDate fechaLlegada;

    private String proveedor;

    private String numeroSeguimiento;

    @Column(length = 1000)
    private String detalle;

    private BigDecimal montoCompra;

    private BigDecimal montoTransferido;

    @Enumerated(EnumType.STRING)
    private Moneda moneda;

    @Enumerated(EnumType.STRING)
    private EstadoCompraProveedor estado;

    private Boolean stockCargado;

    private Boolean diferenciaResuelta;

    @Column(length = 1000)
    private String observacion;

    @OneToMany(mappedBy = "compraProveedor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleCompraProveedor> productos = new ArrayList<>();

    @Transient
    public BigDecimal getDiferenciaTransferida() {
        BigDecimal transferido = montoTransferido != null ? montoTransferido : BigDecimal.ZERO;
        BigDecimal compra = montoCompra != null ? montoCompra : BigDecimal.ZERO;
        return transferido.subtract(compra);
    }
}
