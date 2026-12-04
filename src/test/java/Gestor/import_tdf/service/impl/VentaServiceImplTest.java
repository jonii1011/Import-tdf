package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.dto.CrearVentaRequest;
import Gestor.import_tdf.dto.ProductoVentaRequest;
import Gestor.import_tdf.entity.Cliente;
import Gestor.import_tdf.entity.Producto;
import Gestor.import_tdf.entity.Vendedor;
import Gestor.import_tdf.enums.CategoriaProducto;
import Gestor.import_tdf.enums.EstadoProducto;
import Gestor.import_tdf.enums.OrigenProducto;
import Gestor.import_tdf.enums.TipoAccesorio;
import Gestor.import_tdf.repository.ClienteRepository;
import Gestor.import_tdf.repository.DetalleVentaRepository;
import Gestor.import_tdf.repository.ProductoCanjeRepository;
import Gestor.import_tdf.repository.ProductoRepository;
import Gestor.import_tdf.repository.VendedorRepository;
import Gestor.import_tdf.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private VendedorRepository vendedorRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private ProductoCanjeRepository productoCanjeRepository;

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    private VentaServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new VentaServiceImpl();
        ReflectionTestUtils.setField(service, "ventaRepository", ventaRepository);
        ReflectionTestUtils.setField(service, "clienteRepository", clienteRepository);
        ReflectionTestUtils.setField(service, "vendedorRepository", vendedorRepository);
        ReflectionTestUtils.setField(service, "productoRepository", productoRepository);
        ReflectionTestUtils.setField(service, "productoCanjeRepository", productoCanjeRepository);
        ReflectionTestUtils.setField(service, "detalleVentaRepository", detalleVentaRepository);
    }

    @Test
    void guardaDosEquiposEnCanjeConCostosSeparados() {
        Cliente cliente = new Cliente();
        Vendedor vendedor = new Vendedor();
        vendedor.setId(1L);
        CrearVentaRequest request = new CrearVentaRequest();
        request.setClienteId(1L);
        request.setVendedorId(1L);
        request.setFecha(LocalDate.now());
        request.setCotizacionDolar(new BigDecimal("1500"));
        request.setProductos(List.of());
        request.setPagos(List.of());
        var primero = new Gestor.import_tdf.dto.ProductoCanjeRequest();
        primero.setNombre("iPhone");
        primero.setModelo("16");
        primero.setValorTomadoPesos(new BigDecimal("900000"));
        var segundo = new Gestor.import_tdf.dto.ProductoCanjeRequest();
        segundo.setNombre("Samsung");
        segundo.setModelo("S25");
        segundo.setValorTomadoPesos(new BigDecimal("600000"));
        request.setProductosCanje(List.of(primero, segundo));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(vendedorRepository.findById(1L)).thenReturn(Optional.of(vendedor));
        when(ventaRepository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(i -> i.getArgument(0));
        when(productoRepository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(i -> i.getArgument(0));
        service.crearVenta(request);
        var captor = org.mockito.ArgumentCaptor.forClass(Gestor.import_tdf.entity.ProductoCanje.class);
        verify(productoCanjeRepository, org.mockito.Mockito.times(2)).save(captor.capture());
        org.assertj.core.api.Assertions.assertThat(captor.getAllValues())
                .extracting(c -> c.getProductoRecibido().getPrecioCostoPesos())
                .containsExactly(new BigDecimal("900000"), new BigDecimal("600000"));
        org.assertj.core.api.Assertions.assertThat(captor.getAllValues())
                .allSatisfy(c -> {
                    org.assertj.core.api.Assertions.assertThat(c.getProductoRecibido().getStock()).isEqualTo(1);
                    org.assertj.core.api.Assertions.assertThat(c.getProductoRecibido().getVendedor()).isSameAs(vendedor);
                });
    }

    @Test
    void crearVentaRechazaRegaloAccesorioDeOtroVendedor() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);

        Vendedor vendedorVenta = new Vendedor();
        vendedorVenta.setId(1L);
        vendedorVenta.setNombre("Marilin");

        Vendedor vendedorDelAccesorio = new Vendedor();
        vendedorDelAccesorio.setId(2L);
        vendedorDelAccesorio.setNombre("Jonathan");

        Producto vidrioDeOtroVendedor = new Producto();
        vidrioDeOtroVendedor.setId(10L);
        vidrioDeOtroVendedor.setCategoria(CategoriaProducto.ACCESORIO);
        vidrioDeOtroVendedor.setNombre("Accesorio");
        vidrioDeOtroVendedor.setTipoAccesorio(TipoAccesorio.VIDRIO_TEMPLADO);
        vidrioDeOtroVendedor.setEstadoProducto(EstadoProducto.NUEVO);
        vidrioDeOtroVendedor.setOrigenProducto(OrigenProducto.COMPRA);
        vidrioDeOtroVendedor.setStock(4);
        vidrioDeOtroVendedor.setPrecioCostoPesos(new BigDecimal("1000"));
        vidrioDeOtroVendedor.setPrecioCostoUsd(new BigDecimal("1"));
        vidrioDeOtroVendedor.setPrecioVentaPesos(new BigDecimal("0"));
        vidrioDeOtroVendedor.setVendedor(vendedorDelAccesorio);

        ProductoVentaRequest regalo = new ProductoVentaRequest();
        regalo.setProductoId(10L);
        regalo.setPrecioVentaPesos(BigDecimal.ZERO);

        CrearVentaRequest request = new CrearVentaRequest();
        request.setFecha(LocalDate.now());
        request.setClienteId(1L);
        request.setVendedorId(1L);
        request.setCotizacionDolar(new BigDecimal("1500"));
        request.setProductos(List.of(regalo));
        request.setPagos(List.of());

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(vendedorRepository.findById(1L)).thenReturn(Optional.of(vendedorVenta));
        when(productoRepository.findById(10L)).thenReturn(Optional.of(vidrioDeOtroVendedor));

        assertThatThrownBy(() -> service.crearVenta(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("El producto no pertenece al vendedor seleccionado");

        verify(ventaRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
