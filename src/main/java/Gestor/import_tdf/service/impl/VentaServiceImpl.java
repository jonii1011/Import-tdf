package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.dto.CrearVentaRequest;
import Gestor.import_tdf.dto.PagoVentaRequest;
import Gestor.import_tdf.dto.ProductoVentaRequest;
import Gestor.import_tdf.dto.VentaResumenDTO;
import Gestor.import_tdf.entity.*;
import Gestor.import_tdf.enums.CategoriaProducto;
import Gestor.import_tdf.enums.EstadoProducto;
import Gestor.import_tdf.enums.Moneda;
import Gestor.import_tdf.enums.OrigenProducto;
import Gestor.import_tdf.enums.MetodoPago;
import Gestor.import_tdf.repository.*;
import Gestor.import_tdf.service.VentaService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.time.LocalDate;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VendedorRepository vendedorRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ProductoCanjeRepository productoCanjeRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Override
    public Page<VentaResumenDTO> listarVentas(
            int page, int size, String busqueda, LocalDate fechaDesde,
            LocalDate fechaHasta, Long vendedorId, MetodoPago metodoPago
    ) {

        Pageable pageable = PageRequest.of(page, size);

        String texto = busqueda == null || busqueda.isBlank() ? null : busqueda.trim();
        return ventaRepository.buscarVentas(
                texto, fechaDesde, fechaHasta, vendedorId, metodoPago, pageable
        ).map(this::crearResumenVenta);
    }

    private VentaResumenDTO crearResumenVenta(Venta venta) {
        return new VentaResumenDTO(
                venta.getId(),
                venta.getFecha(),
                new VentaResumenDTO.PersonaResumenDTO(
                        venta.getCliente().getId(),
                        venta.getCliente().getNombre(),
                        venta.getCliente().getApellido()
                ),
                new VentaResumenDTO.PersonaResumenDTO(
                        venta.getVendedor().getId(),
                        venta.getVendedor().getNombre(),
                        venta.getVendedor().getApellido()
                ),
                venta.getPagos()
                        .stream()
                        .map((pago) -> new VentaResumenDTO.PagoResumenDTO(
                                pago.getId(),
                                pago.getMetodoPago(),
                                pago.getMoneda(),
                                pago.getMonto()
                        ))
                        .toList(),
                venta.getTotalVentaPesos(),
                venta.getGananciaTotalPesos(),
                venta.getObservacion(),
                venta.getRentabilidadPorcentaje()
        );
    }

    @Override
    public Venta buscarPorId(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
    }

    @Override
    @Transactional
    public Venta crearVenta(CrearVentaRequest request) {

        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        Vendedor vendedor = vendedorRepository.findById(request.getVendedorId())
                .orElseThrow(() -> new RuntimeException("Vendedor no encontrado"));

        Venta venta = new Venta();
        venta.setFecha(request.getFecha());
        venta.setCliente(cliente);
        venta.setVendedor(vendedor);
        venta.setCotizacionDolar(request.getCotizacionDolar());
        venta.setObservacion(request.getObservacion());

        BigDecimal totalVenta = BigDecimal.ZERO;
        BigDecimal gananciaTotal = BigDecimal.ZERO;

        for (ProductoVentaRequest productoRequest : request.getProductos()) {

            Producto producto = productoRepository.findById(productoRequest.getProductoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            if (producto.getStock() == null || producto.getStock() <= 0) {
                throw new RuntimeException("Producto sin stock");
            }

            boolean esAccesorio = producto.getCategoria() == CategoriaProducto.ACCESORIO;
            boolean perteneceAlVendedor =
                    producto.getVendedor() != null &&
                    Objects.equals(producto.getVendedor().getId(), vendedor.getId());
            boolean esAccesorioComun = esAccesorio && producto.getVendedor() == null;

            if (!perteneceAlVendedor && !esAccesorioComun) {
                throw new RuntimeException("El producto no pertenece al vendedor seleccionado");
            }

            BigDecimal precioVenta = productoRequest.getPrecioVentaPesos();

            if (precioVenta == null || precioVenta.compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("El precio de venta no puede ser negativo");
            }

            BigDecimal costoPesos = producto.getPrecioCostoPesos();
            BigDecimal gananciaPesos = precioVenta.subtract(costoPesos);

            BigDecimal gananciaUsd = gananciaPesos.divide(
                    request.getCotizacionDolar(),
                    2,
                    RoundingMode.HALF_UP
            );

            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setPrecioVentaPesos(precioVenta);
            detalle.setPrecioCostoUsd(producto.getPrecioCostoUsd());
            detalle.setPrecioCostoPesos(costoPesos);
            detalle.setGananciaPesos(gananciaPesos);
            detalle.setGananciaUsd(gananciaUsd);

            venta.getDetalles().add(detalle);

            producto.setStock(producto.getStock() - 1);
            productoRepository.save(producto);

            totalVenta = totalVenta.add(precioVenta);
            gananciaTotal = gananciaTotal.add(gananciaPesos);
        }

        for (PagoVentaRequest pagoRequest : request.getPagos()) {

            PagoVenta pago = new PagoVenta();
            pago.setVenta(venta);
            pago.setMetodoPago(pagoRequest.getMetodoPago());
            pago.setMoneda(pagoRequest.getMoneda());
            pago.setMonto(pagoRequest.getMonto());
            pago.setCotizacionUsada(pagoRequest.getCotizacionUsada());

            BigDecimal montoConvertidoPesos;

            if (pagoRequest.getMoneda() == Moneda.PESOS) {
                montoConvertidoPesos = pagoRequest.getMonto();
            } else {
                montoConvertidoPesos = pagoRequest.getMonto().multiply(pagoRequest.getCotizacionUsada());
            }

            pago.setMontoConvertidoPesos(montoConvertidoPesos);

            venta.getPagos().add(pago);
        }

        venta.setTotalVentaPesos(totalVenta);
        venta.setGananciaTotalPesos(gananciaTotal);

        Venta ventaGuardada = ventaRepository.save(venta);

        List<Gestor.import_tdf.dto.ProductoCanjeRequest> canjes = request.getProductosCanje();
        if (canjes == null) {
            canjes = request.getProductoCanje() == null ? List.of() : List.of(request.getProductoCanje());
        }
        for (var canjeRequest : canjes) {
            if (canjeRequest == null || canjeRequest.getValorTomadoPesos() == null
                    || canjeRequest.getValorTomadoPesos().signum() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El valor de cada canje debe ser mayor a cero");
            }

            Producto productoRecibido = new Producto();

            productoRecibido.setNombre(canjeRequest.getNombre());
            productoRecibido.setCategoria(canjeRequest.getCategoria());
            productoRecibido.setMarca(canjeRequest.getMarca());
            productoRecibido.setModelo(canjeRequest.getModelo());
            productoRecibido.setVarianteProducto(canjeRequest.getVarianteProducto());
            productoRecibido.setCapacidad(canjeRequest.getCapacidad());
            productoRecibido.setColor(canjeRequest.getColor());
            productoRecibido.setCondicionBateria(canjeRequest.getCondicionBateria());

            productoRecibido.setEstadoProducto(EstadoProducto.USADO);
            productoRecibido.setOrigenProducto(OrigenProducto.CANJE);
            productoRecibido.setStock(1);

            productoRecibido.setPrecioCostoPesos(canjeRequest.getValorTomadoPesos());
            productoRecibido.setPrecioCostoUsd(
                    canjeRequest.getValorTomadoPesos()
                            .divide(request.getCotizacionDolar(), 2, RoundingMode.HALF_UP)
            );
            productoRecibido.setPrecioVentaPesos(canjeRequest.getPrecioVentaEstimadoPesos());

            productoRecibido.setFechaIngreso(request.getFecha());
            productoRecibido.setVendedor(vendedor);
            productoRecibido.setVentaOrigenCanje(ventaGuardada);

            Producto productoGuardado = productoRepository.save(productoRecibido);

            ProductoCanje productoCanje = new ProductoCanje();
            productoCanje.setVenta(ventaGuardada);
            productoCanje.setProductoRecibido(productoGuardado);
            productoCanje.setValorTomadoPesos(canjeRequest.getValorTomadoPesos());
            productoCanje.setPrecioVentaEstimadoPesos(canjeRequest.getPrecioVentaEstimadoPesos());
            productoCanje.setObservacion(canjeRequest.getObservacion());

            productoCanjeRepository.save(productoCanje);
        }

        return ventaGuardada;
    }

    @Override
    @Transactional
    public void eliminarVenta(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));

        for (ProductoCanje canje : venta.getProductosCanje()) {
            Producto productoRecibido = canje.getProductoRecibido();

            if (productoRecibido == null) {
                continue;
            }

            boolean productoCanjeFueVendido =
                    detalleVentaRepository.countByProductoId(productoRecibido.getId()) > 0;

            if (productoCanjeFueVendido || !Objects.equals(productoRecibido.getStock(), 1)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No se puede eliminar la venta porque el producto recibido en canje ya fue modificado o vendido."
                );
            }

            canje.setProductoRecibido(null);
            productoCanjeRepository.save(canje);
            productoCanjeRepository.flush();

            productoRecibido.setVentaOrigenCanje(null);
            productoRepository.delete(productoRecibido);
        }

        for (DetalleVenta detalle : venta.getDetalles()) {
            Producto producto = detalle.getProducto();

            if (producto == null) {
                continue;
            }

            int stockActual = producto.getStock() == null ? 0 : producto.getStock();
            producto.setStock(stockActual + 1);
            productoRepository.save(producto);
        }

        ventaRepository.delete(venta);
    }
}
