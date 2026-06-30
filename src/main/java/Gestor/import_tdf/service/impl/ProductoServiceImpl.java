package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.entity.Producto;
import Gestor.import_tdf.enums.CategoriaProducto;
import Gestor.import_tdf.repository.ProductoRepository;
import Gestor.import_tdf.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public Page<Producto> listarProductosPaginados(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productoRepository.findAll(pageable);
    }

    @Override
    public Page<Producto> listarProductosConStockPaginados(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productoRepository.findByStockGreaterThan(0, pageable);
    }

    @Override
    public List<Producto> buscarProductosConStock(String texto) {
        String[] palabras = texto.toLowerCase().trim().split("\\s+");

        return productoRepository.findByStockGreaterThan(0)
                .stream()
                .filter(producto -> {
                    String textoProducto = (
                            (producto.getNombre() != null ? producto.getNombre() : "") + " " +
                                    (producto.getCategoria() != null ? producto.getCategoria().name() : "") + " " +
                                    (producto.getModelo() != null ? producto.getModelo() : "") + " " +
                                    (producto.getVarianteProducto() != null ? producto.getVarianteProducto().name() : "") + " " +
                                    (producto.getCapacidad() != null ? producto.getCapacidad() : "") + " " +
                                    (producto.getColor() != null ? producto.getColor() : "") + " " +
                                    (producto.getTipoAccesorio() != null ? producto.getTipoAccesorio().name() : "")
                    ).toLowerCase();

                    return Arrays.stream(palabras)
                            .allMatch(textoProducto::contains);
                })
                .limit(10)
                .toList();
    }

    @Override
    public Page<Producto> listarProductosConStockFiltrados(
            int page,
            int size,
            String busqueda,
            CategoriaProducto categoria,
            Long vendedorId
    ) {
        Pageable pageable = PageRequest.of(page, size);

        if (busqueda != null && busqueda.trim().isEmpty()) {
            busqueda = null;
        }

        return productoRepository.buscarProductosConFiltros(
                busqueda,
                categoria,
                vendedorId,
                pageable
        );
    }

    // BUSCAR POR ID
    @Override
    public Producto buscarPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
    }

    // CREAR
    @Override
    public Producto guardarProducto(Producto producto) {
        return productoRepository.save(producto);
    }

    // ACTUALIZAR
    @Override
    public Producto actualizarProducto(Long id, Producto productoActualizado) {

        Producto producto = buscarPorId(id);

        producto.setNombre(productoActualizado.getNombre());
        producto.setCategoria(productoActualizado.getCategoria());
        producto.setMarca(productoActualizado.getMarca());
        producto.setModelo(productoActualizado.getModelo());
        producto.setCapacidad(productoActualizado.getCapacidad());
        producto.setColor(productoActualizado.getColor());
        producto.setEstadoProducto(productoActualizado.getEstadoProducto());
        producto.setStock(productoActualizado.getStock());
        producto.setOrigenProducto(productoActualizado.getOrigenProducto());
        producto.setPrecioCostoUsd(productoActualizado.getPrecioCostoUsd());
        producto.setPrecioCostoPesos(productoActualizado.getPrecioCostoPesos());
        producto.setPrecioVentaPesos(productoActualizado.getPrecioVentaPesos());
        producto.setFechaIngreso(productoActualizado.getFechaIngreso());
        producto.setVendedor(productoActualizado.getVendedor());

        return productoRepository.save(producto);
    }

    // ELIMINAR
    @Override
    public void eliminarProducto(Long id) {

        Producto producto = buscarPorId(id);

        productoRepository.delete(producto);
    }
}