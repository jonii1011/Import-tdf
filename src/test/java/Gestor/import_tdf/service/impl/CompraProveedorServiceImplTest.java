package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.entity.CompraProveedor;
import Gestor.import_tdf.entity.Cliente;
import Gestor.import_tdf.entity.DetalleCompraProveedor;
import Gestor.import_tdf.entity.Producto;
import Gestor.import_tdf.entity.Venta;
import Gestor.import_tdf.entity.Vendedor;
import Gestor.import_tdf.enums.CategoriaProducto;
import Gestor.import_tdf.enums.EstadoProducto;
import Gestor.import_tdf.enums.OrigenProducto;
import Gestor.import_tdf.enums.VarianteProducto;
import Gestor.import_tdf.repository.CompraProveedorRepository;
import Gestor.import_tdf.repository.ProductoRepository;
import Gestor.import_tdf.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;

@ExtendWith(MockitoExtension.class)
class CompraProveedorServiceImplTest {

    @Mock
    private CompraProveedorRepository compraProveedorRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private VentaRepository ventaRepository;

    private CompraProveedorServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CompraProveedorServiceImpl();
        ReflectionTestUtils.setField(service, "compraProveedorRepository", compraProveedorRepository);
        ReflectionTestUtils.setField(service, "productoRepository", productoRepository);
        ReflectionTestUtils.setField(service, "ventaRepository", ventaRepository);
    }

    @Test
    void recibirCompraSumaStockEnProductoExistenteYConservaCostoYVentaMasAltos() {
        Vendedor vendedor = new Vendedor();
        vendedor.setId(1L);

        Producto existente = new Producto();
        existente.setId(10L);
        existente.setCategoria(CategoriaProducto.IPHONE);
        existente.setNombre("iPhone");
        existente.setMarca("Apple");
        existente.setModelo("17");
        existente.setCapacidad("256GB");
        existente.setColor("Silver");
        existente.setVarianteProducto(VarianteProducto.PRO_MAX);
        existente.setEstadoProducto(EstadoProducto.NUEVO);
        existente.setOrigenProducto(OrigenProducto.COMPRA);
        existente.setStock(2);
        existente.setPrecioCostoUsd(new BigDecimal("1160"));
        existente.setPrecioCostoPesos(new BigDecimal("1844400"));
        existente.setPrecioVentaPesos(new BigDecimal("2340000"));
        existente.setVendedor(vendedor);

        DetalleCompraProveedor detalle = new DetalleCompraProveedor();
        detalle.setCategoria(CategoriaProducto.IPHONE);
        detalle.setNombre("iPhone");
        detalle.setMarca("Apple");
        detalle.setModelo("17");
        detalle.setCapacidad("256GB");
        detalle.setColor("Silver");
        detalle.setVarianteProducto(VarianteProducto.PRO_MAX);
        detalle.setEstadoProducto(EstadoProducto.NUEVO);
        detalle.setCantidad(1);
        detalle.setPrecioCostoUsd(new BigDecimal("1270"));
        detalle.setPrecioCostoPesos(new BigDecimal("2027619"));
        detalle.setPrecioVentaPesos(new BigDecimal("2400000"));
        detalle.setVendedor(vendedor);

        CompraProveedor compra = new CompraProveedor();
        compra.setId(99L);
        compra.setStockCargado(false);
        compra.setProductos(List.of(detalle));

        when(compraProveedorRepository.findById(99L)).thenReturn(Optional.of(compra));
        when(productoRepository.findByStockGreaterThan(0)).thenReturn(List.of(existente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(compraProveedorRepository.save(compra)).thenReturn(compra);

        service.recibirCompra(99L);

        assertThat(existente.getStock()).isEqualTo(3);
        assertThat(existente.getPrecioCostoUsd()).isEqualByComparingTo("1270");
        assertThat(existente.getPrecioCostoPesos()).isEqualByComparingTo("2027619");
        assertThat(existente.getPrecioVentaPesos()).isEqualByComparingTo("2400000");
        assertThat(detalle.getProductoStockId()).isEqualTo(10L);
        assertThat(detalle.getCantidadCargadaStock()).isEqualTo(1);
        verify(productoRepository).save(existente);
        verify(productoRepository, never()).save(argThatProductoNuevo());
    }

    private Producto argThatProductoNuevo() {
        return org.mockito.ArgumentMatchers.argThat(producto -> producto != null && producto.getId() == null);
    }

    @Test
    void recibirCompraAPedidoPagadoCompletoRegistraSoloGananciaSinCargarStock() {
        Cliente cliente = new Cliente();
        cliente.setId(5L);
        cliente.setNombre("Alan");

        Vendedor vendedor = new Vendedor();
        vendedor.setId(1L);
        vendedor.setNombre("Jonathan");

        DetalleCompraProveedor detalle = new DetalleCompraProveedor();
        detalle.setCategoria(CategoriaProducto.IPHONE);
        detalle.setNombre("iPhone");
        detalle.setMarca("Apple");
        detalle.setModelo("17");
        detalle.setCapacidad("256GB");
        detalle.setColor("Black");
        detalle.setVarianteProducto(VarianteProducto.PRO);
        detalle.setEstadoProducto(EstadoProducto.NUEVO);
        detalle.setCantidad(1);
        detalle.setPrecioCostoPesos(new BigDecimal("2000000"));
        detalle.setPrecioVentaPesos(new BigDecimal("2300000"));
        detalle.setAPedido(true);
        detalle.setPedidoPagadoCompleto(true);
        detalle.setClientePedido(cliente);
        detalle.setVendedor(vendedor);

        CompraProveedor compra = new CompraProveedor();
        compra.setId(100L);
        compra.setNumeroSeguimiento("TRACK-123");
        compra.setStockCargado(false);
        compra.setProductos(List.of(detalle));

        when(compraProveedorRepository.findById(100L)).thenReturn(Optional.of(compra));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> {
            Venta venta = invocation.getArgument(0);
            venta.setId(77L);
            return venta;
        });
        when(compraProveedorRepository.save(compra)).thenReturn(compra);

        service.recibirCompra(100L);

        verify(productoRepository, never()).save(any(Producto.class));
        verify(productoRepository, never()).findByStockGreaterThan(0);
        verify(ventaRepository).save(argThat(venta ->
                Boolean.TRUE.equals(venta.getVentaAPedido())
                        && venta.getTotalVentaPesos().compareTo(BigDecimal.ZERO) == 0
                        && venta.getGananciaTotalPesos().compareTo(new BigDecimal("300000")) == 0
                        && venta.getCliente().getId().equals(5L)
                        && venta.getVendedor().getId().equals(1L)
                        && venta.getObservacion().contains("TRACK-123")
        ));
        assertThat(detalle.getGananciaPedidoRegistrada()).isTrue();
        assertThat(detalle.getVentaGananciaPedidoId()).isEqualTo(77L);
        assertThat(detalle.getCantidadCargadaStock()).isZero();
        assertThat(compra.getStockCargado()).isTrue();
    }
}
