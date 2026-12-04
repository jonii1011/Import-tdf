package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.entity.CompraProveedor;
import Gestor.import_tdf.entity.DetalleCompraProveedor;
import Gestor.import_tdf.entity.Producto;
import Gestor.import_tdf.entity.Venta;
import Gestor.import_tdf.enums.EstadoCompraProveedor;
import Gestor.import_tdf.enums.Moneda;
import Gestor.import_tdf.enums.OrigenProducto;
import Gestor.import_tdf.repository.CompraProveedorRepository;
import Gestor.import_tdf.repository.ProductoRepository;
import Gestor.import_tdf.repository.VentaRepository;
import Gestor.import_tdf.service.CompraProveedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class CompraProveedorServiceImpl implements CompraProveedorService {

    @Autowired
    private CompraProveedorRepository compraProveedorRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Override
    public List<CompraProveedor> listarCompras() {
        return compraProveedorRepository.findAllByOrderByFechaCompraDescIdDesc();
    }

    @Override
    public CompraProveedor buscarPorId(Long id) {
        return compraProveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compra no encontrada"));
    }

    @Override
    public CompraProveedor crearCompra(CompraProveedor compraProveedor) {
        if (compraProveedor.getMoneda() == null) {
            compraProveedor.setMoneda(Moneda.USDT);
        }

        if (compraProveedor.getEstado() == null) {
            compraProveedor.setEstado(EstadoCompraProveedor.PENDIENTE);
        }

        if (compraProveedor.getStockCargado() == null) {
            compraProveedor.setStockCargado(false);
        }

        if (compraProveedor.getDiferenciaResuelta() == null) {
            compraProveedor.setDiferenciaResuelta(false);
        }

        prepararProductos(compraProveedor);

        return compraProveedorRepository.save(compraProveedor);
    }

    @Override
    public CompraProveedor actualizarCompra(Long id, CompraProveedor compraActualizada) {
        CompraProveedor compra = buscarPorId(id);

        compra.setFechaCompra(compraActualizada.getFechaCompra());
        compra.setFechaLlegada(compraActualizada.getFechaLlegada());
        compra.setProveedor(compraActualizada.getProveedor());
        compra.setNumeroSeguimiento(compraActualizada.getNumeroSeguimiento());
        compra.setDetalle(compraActualizada.getDetalle());
        compra.setMontoCompra(compraActualizada.getMontoCompra());
        compra.setMontoTransferido(compraActualizada.getMontoTransferido());
        compra.setMoneda(compraActualizada.getMoneda());
        compra.setEstado(compraActualizada.getEstado());
        compra.setStockCargado(Boolean.TRUE.equals(compraActualizada.getStockCargado()));
        compra.setDiferenciaResuelta(Boolean.TRUE.equals(compraActualizada.getDiferenciaResuelta()));
        compra.setObservacion(compraActualizada.getObservacion());
        compra.getProductos().clear();

        if (compraActualizada.getProductos() != null) {
            compraActualizada.getProductos().forEach(producto -> {
                producto.setCompraProveedor(compra);
                if (producto.getCantidad() == null || producto.getCantidad() <= 0) {
                    producto.setCantidad(1);
                }
                compra.getProductos().add(producto);
            });
        }

        return compraProveedorRepository.save(compra);
    }

    @Override
    public CompraProveedor resolverDiferencia(Long id) {
        CompraProveedor compra = buscarPorId(id);
        compra.setDiferenciaResuelta(true);
        return compraProveedorRepository.save(compra);
    }

    @Override
    public CompraProveedor cambiarEstado(Long id, EstadoCompraProveedor estado) {
        CompraProveedor compra = buscarPorId(id);
        compra.setEstado(estado);

        if (estado == EstadoCompraProveedor.RECIBIDA && compra.getFechaLlegada() == null) {
            compra.setFechaLlegada(LocalDate.now());
        }

        return compraProveedorRepository.save(compra);
    }

    @Override
    public CompraProveedor actualizarImportes(Long id, CompraProveedor compraActualizada) {
        CompraProveedor compra = buscarPorId(id);

        compra.setMontoCompra(compraActualizada.getMontoCompra());
        compra.setMontoTransferido(compraActualizada.getMontoTransferido());
        compra.setMoneda(compraActualizada.getMoneda());
        compra.setObservacion(compraActualizada.getObservacion());

        if (compra.getDiferenciaTransferida().compareTo(java.math.BigDecimal.ZERO) != 0) {
            compra.setDiferenciaResuelta(false);
        }

        return compraProveedorRepository.save(compra);
    }

    @Override
    public CompraProveedor recibirCompra(Long id) {
        CompraProveedor compra = buscarPorId(id);

        if (Boolean.TRUE.equals(compra.getStockCargado())) {
            compra.setEstado(EstadoCompraProveedor.RECIBIDA);
            return compra;
        }

        if (compra.getProductos() != null) {
            compra.getProductos().forEach(detalle -> {
                int cantidad = detalle.getCantidad() != null && detalle.getCantidad() > 0
                        ? detalle.getCantidad()
                        : 1;

                if (Boolean.TRUE.equals(detalle.getAPedido())) {
                    registrarGananciaPedidoSiCorresponde(compra, detalle);
                    return;
                }

                Producto producto = buscarProductoExistenteParaSumar(detalle);

                if (producto == null) {
                    producto = crearProductoDesdeDetalle(compra, detalle, cantidad);
                } else {
                    producto.setPrecioCostoUsd(mayorCosto(producto.getPrecioCostoUsd(), detalle.getPrecioCostoUsd()));
                    producto.setPrecioCostoPesos(mayorCosto(producto.getPrecioCostoPesos(), detalle.getPrecioCostoPesos()));
                    producto.setPrecioVentaPesos(mayorCosto(producto.getPrecioVentaPesos(), detalle.getPrecioVentaPesos()));
                    producto.setStock((producto.getStock() != null ? producto.getStock() : 0) + cantidad);
                }

                Producto productoGuardado = productoRepository.save(producto);
                detalle.setProductoStockId(productoGuardado.getId());
                detalle.setCantidadCargadaStock(cantidad);
            });
        }

        compra.setEstado(EstadoCompraProveedor.RECIBIDA);
        compra.setFechaLlegada(LocalDate.now());
        compra.setStockCargado(true);

        return compraProveedorRepository.save(compra);
    }

    @Override
    public CompraProveedor deshacerRecepcion(Long id) {
        CompraProveedor compra = buscarPorId(id);

        if (compra.getProductos() != null) {
            compra.getProductos().forEach(detalle -> {
                if (Boolean.TRUE.equals(detalle.getAPedido())) {
                    deshacerGananciaPedido(detalle);
                    return;
                }

                if (detalle.getProductoStockId() != null) {
                    productoRepository.findById(detalle.getProductoStockId())
                            .ifPresent(producto -> restarStockRecibido(compra, detalle, producto));
                    detalle.setProductoStockId(null);
                    detalle.setCantidadCargadaStock(null);
                    return;
                }

                buscarProductoCreadoSinTrazabilidad(compra, detalle)
                        .stream()
                        .findFirst()
                        .ifPresent(productoRepository::delete);
            });
        }

        List<Producto> productosCreadosPorCompra = productoRepository.findByCompraOrigenId(compra.getId());
        if (!productosCreadosPorCompra.isEmpty()) {
            productoRepository.deleteAll(productosCreadosPorCompra);
        }

        compra.setEstado(EstadoCompraProveedor.PENDIENTE);
        compra.setFechaLlegada(null);
        compra.setStockCargado(false);

        return compraProveedorRepository.save(compra);
    }

    @Override
    public CompraProveedor registrarGananciaPedido(Long compraId, Long detalleId) {
        CompraProveedor compra = buscarPorId(compraId);
        DetalleCompraProveedor detalle = compra.getProductos()
                .stream()
                .filter(item -> Objects.equals(item.getId(), detalleId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Producto a pedido no encontrado"));

        if (!Boolean.TRUE.equals(detalle.getAPedido())) {
            throw new RuntimeException("El producto no es a pedido");
        }

        detalle.setPedidoPagadoCompleto(true);
        registrarGananciaPedidoSiCorresponde(compra, detalle);

        return compraProveedorRepository.save(compra);
    }

    private void deshacerGananciaPedido(DetalleCompraProveedor detalle) {
        if (detalle.getVentaGananciaPedidoId() != null) {
            ventaRepository.findById(detalle.getVentaGananciaPedidoId())
                    .ifPresent(ventaRepository::delete);
        }

        detalle.setVentaGananciaPedidoId(null);
        detalle.setGananciaPedidoRegistrada(false);
        detalle.setCantidadCargadaStock(null);
    }

    @Override
    public void eliminarCompra(Long id) {
        CompraProveedor compra = buscarPorId(id);
        compraProveedorRepository.delete(compra);
    }

    private void prepararProductos(CompraProveedor compraProveedor) {
        if (compraProveedor.getProductos() == null) return;

        for (DetalleCompraProveedor producto : compraProveedor.getProductos()) {
            producto.setCompraProveedor(compraProveedor);
            if (producto.getCantidad() == null || producto.getCantidad() <= 0) {
                producto.setCantidad(1);
            }
            if (producto.getAPedido() == null) {
                producto.setAPedido(false);
            }
            if (producto.getPedidoPagadoCompleto() == null) {
                producto.setPedidoPagadoCompleto(false);
            }
            if (producto.getGananciaPedidoRegistrada() == null) {
                producto.setGananciaPedidoRegistrada(false);
            }
        }
    }

    private void registrarGananciaPedidoSiCorresponde(
            CompraProveedor compra,
            DetalleCompraProveedor detalle
    ) {
        if (!Boolean.TRUE.equals(detalle.getPedidoPagadoCompleto())) return;
        if (Boolean.TRUE.equals(detalle.getGananciaPedidoRegistrada())) return;

        if (detalle.getClientePedido() == null || detalle.getClientePedido().getId() == null) {
            throw new RuntimeException("El pedido necesita cliente para registrar la ganancia");
        }

        if (detalle.getVendedor() == null || detalle.getVendedor().getId() == null) {
            throw new RuntimeException("El pedido necesita vendedor para registrar la ganancia");
        }

        BigDecimal precioVenta = detalle.getPrecioVentaPesos() != null ? detalle.getPrecioVentaPesos() : BigDecimal.ZERO;
        BigDecimal costo = detalle.getPrecioCostoPesos() != null ? detalle.getPrecioCostoPesos() : BigDecimal.ZERO;
        int cantidad = detalle.getCantidad() != null && detalle.getCantidad() > 0 ? detalle.getCantidad() : 1;
        BigDecimal ganancia = precioVenta.subtract(costo).multiply(BigDecimal.valueOf(cantidad));

        Venta venta = new Venta();
        venta.setFecha(LocalDate.now());
        venta.setCliente(detalle.getClientePedido());
        venta.setVendedor(detalle.getVendedor());
        venta.setCotizacionDolar(BigDecimal.ZERO);
        venta.setTotalVentaPesos(BigDecimal.ZERO);
        venta.setGananciaTotalPesos(ganancia);
        venta.setVentaAPedido(true);
        venta.setObservacion("Venta a pedido - " + formatearItemPedido(detalle)
                + (compra.getNumeroSeguimiento() != null && !compra.getNumeroSeguimiento().isBlank()
                ? " - Seguimiento: " + compra.getNumeroSeguimiento()
                : ""));

        Venta ventaGuardada = ventaRepository.save(venta);
        detalle.setVentaGananciaPedidoId(ventaGuardada.getId());
        detalle.setGananciaPedidoRegistrada(true);
        detalle.setCantidadCargadaStock(0);
    }

    private String formatearItemPedido(DetalleCompraProveedor detalle) {
        return String.join(" ", List.of(
                detalle.getNombre() != null ? detalle.getNombre() : "",
                detalle.getModelo() != null ? detalle.getModelo() : "",
                detalle.getVarianteProducto() != null ? detalle.getVarianteProducto().name().replace("_", " ") : "",
                detalle.getCapacidad() != null ? detalle.getCapacidad() : "",
                detalle.getColor() != null ? detalle.getColor() : ""
        )).replaceAll("\\s+", " ").trim();
    }

    private Producto crearProductoDesdeDetalle(
            CompraProveedor compra,
            DetalleCompraProveedor detalle,
            Integer cantidad
    ) {
        Producto producto = new Producto();
        producto.setNombre(detalle.getNombre());
        producto.setCategoria(detalle.getCategoria());
        producto.setMarca(detalle.getMarca());
        producto.setModelo(detalle.getModelo());
        producto.setCapacidad(detalle.getCapacidad());
        producto.setColor(detalle.getColor());
        producto.setVarianteProducto(detalle.getVarianteProducto());
        producto.setEstadoProducto(detalle.getEstadoProducto());
        producto.setCondicionBateria(detalle.getCondicionBateria());
        producto.setTipoAccesorio(detalle.getTipoAccesorio());
        producto.setStock(cantidad);
        producto.setOrigenProducto(OrigenProducto.COMPRA);
        producto.setPrecioCostoUsd(detalle.getPrecioCostoUsd());
        producto.setPrecioCostoPesos(detalle.getPrecioCostoPesos());
        producto.setPrecioVentaPesos(detalle.getPrecioVentaPesos());
        producto.setFechaIngreso(LocalDate.now());
        producto.setVendedor(detalle.getVendedor());
        producto.setCompraOrigen(compra);

        return producto;
    }

    private Producto buscarProductoExistenteParaSumar(DetalleCompraProveedor detalle) {
        return productoRepository.findByStockGreaterThan(0)
                .stream()
                .filter(producto -> producto.getVentaOrigenCanje() == null)
                .filter(producto -> Objects.equals(producto.getOrigenProducto(), OrigenProducto.COMPRA))
                .filter(producto -> coincideConDetalle(producto, detalle))
                .findFirst()
                .orElse(null);
    }

    private void restarStockRecibido(
            CompraProveedor compra,
            DetalleCompraProveedor detalle,
            Producto producto
    ) {
        int cantidad = detalle.getCantidadCargadaStock() != null && detalle.getCantidadCargadaStock() > 0
                ? detalle.getCantidadCargadaStock()
                : detalle.getCantidad() != null && detalle.getCantidad() > 0
                ? detalle.getCantidad()
                : 1;
        int stockActual = producto.getStock() != null ? producto.getStock() : 0;

        if (producto.getCompraOrigen() != null && Objects.equals(producto.getCompraOrigen().getId(), compra.getId())) {
            productoRepository.delete(producto);
            return;
        }

        producto.setStock(Math.max(stockActual - cantidad, 0));
        productoRepository.save(producto);
    }

    private boolean coincideConDetalle(Producto producto, DetalleCompraProveedor detalle) {
        return Objects.equals(producto.getCategoria(), detalle.getCategoria())
                && Objects.equals(producto.getNombre(), detalle.getNombre())
                && Objects.equals(producto.getMarca(), detalle.getMarca())
                && Objects.equals(producto.getModelo(), detalle.getModelo())
                && Objects.equals(producto.getCapacidad(), detalle.getCapacidad())
                && Objects.equals(producto.getColor(), detalle.getColor())
                && Objects.equals(producto.getVarianteProducto(), detalle.getVarianteProducto())
                && Objects.equals(producto.getEstadoProducto(), detalle.getEstadoProducto())
                && Objects.equals(producto.getCondicionBateria(), detalle.getCondicionBateria())
                && Objects.equals(producto.getTipoAccesorio(), detalle.getTipoAccesorio())
                && Objects.equals(
                producto.getVendedor() != null ? producto.getVendedor().getId() : null,
                detalle.getVendedor() != null ? detalle.getVendedor().getId() : null
        );
    }

    private BigDecimal mayorCosto(BigDecimal actual, BigDecimal entrante) {
        if (actual == null) return entrante;
        if (entrante == null) return actual;
        return actual.compareTo(entrante) >= 0 ? actual : entrante;
    }

    private List<Producto> buscarProductoCreadoSinTrazabilidad(
            CompraProveedor compra,
            DetalleCompraProveedor detalle
    ) {
        LocalDate fechaIngreso = compra.getFechaLlegada() != null
                ? compra.getFechaLlegada()
                : LocalDate.now();

        return productoRepository.findAll()
                .stream()
                .filter(producto -> producto.getCompraOrigen() == null)
                .filter(producto -> producto.getVentaOrigenCanje() == null)
                .filter(producto -> Objects.equals(producto.getFechaIngreso(), fechaIngreso))
                .filter(producto -> coincideConDetalle(producto, detalle))
                .filter(producto -> Objects.equals(producto.getStock(), detalle.getCantidad()))
                .toList();
    }
}
