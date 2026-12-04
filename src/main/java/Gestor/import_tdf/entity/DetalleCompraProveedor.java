package Gestor.import_tdf.entity;

import Gestor.import_tdf.enums.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleCompraProveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private CategoriaProducto categoria;

    private String nombre;

    private String marca;

    private String modelo;

    private String capacidad;

    private String color;

    @Enumerated(EnumType.STRING)
    private VarianteProducto varianteProducto;

    @Enumerated(EnumType.STRING)
    private EstadoProducto estadoProducto;

    private Integer condicionBateria;

    @Enumerated(EnumType.STRING)
    private TipoAccesorio tipoAccesorio;

    private Integer cantidad;

    private BigDecimal precioCostoUsd;

    private BigDecimal precioCostoPesos;

    private BigDecimal precioVentaPesos;

    @JsonProperty("aPedido")
    private Boolean aPedido;

    private Boolean pedidoPagadoCompleto;

    private Boolean gananciaPedidoRegistrada;

    private Long ventaGananciaPedidoId;

    @ManyToOne
    @JoinColumn(name = "cliente_pedido_id")
    private Cliente clientePedido;

    private Long productoStockId;

    private Integer cantidadCargadaStock;

    @ManyToOne
    @JoinColumn(name = "vendedor_id")
    private Vendedor vendedor;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "compra_proveedor_id")
    private CompraProveedor compraProveedor;
}
