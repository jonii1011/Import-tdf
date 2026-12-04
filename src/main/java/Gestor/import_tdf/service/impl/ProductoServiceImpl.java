package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.entity.Producto;
import Gestor.import_tdf.enums.CategoriaProducto;
import Gestor.import_tdf.enums.OrigenProducto;
import Gestor.import_tdf.repository.DetalleVentaRepository;
import Gestor.import_tdf.repository.ProductoRepository;
import Gestor.import_tdf.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ProductoServiceImpl implements ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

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

        if (busqueda != null) {
            String[] palabras = busqueda.toLowerCase().trim().split("\\s+");

            List<Producto> productosFiltrados = productoRepository.findByStockGreaterThan(0)
                    .stream()
                    .filter(producto -> categoria == null || producto.getCategoria() == categoria)
                    .filter(producto ->
                            vendedorId == null ||
                                    (producto.getVendedor() != null &&
                                            producto.getVendedor().getId().equals(vendedorId))
                    )
                    .filter(producto -> {
                        String textoProducto = (
                                (producto.getNombre() != null ? producto.getNombre() : "") + " " +
                                        (producto.getCategoria() != null ? producto.getCategoria().name() : "") + " " +
                                        (producto.getModelo() != null ? producto.getModelo() : "") + " " +
                                        (producto.getVarianteProducto() != null ? producto.getVarianteProducto().name().replace("_", " ") : "") + " " +
                                        (producto.getCapacidad() != null ? producto.getCapacidad() : "") + " " +
                                        (producto.getColor() != null ? producto.getColor() : "") + " " +
                                        (producto.getTipoAccesorio() != null ? producto.getTipoAccesorio().name().replace("_", " ") : "")
                        ).toLowerCase();

                        return Arrays.stream(palabras).allMatch(textoProducto::contains);
                    })
                    .sorted(Comparator.comparing(Producto::getId).reversed())
                    .toList();

            int inicio = Math.min((int) pageable.getOffset(), productosFiltrados.size());
            int fin = Math.min(inicio + pageable.getPageSize(), productosFiltrados.size());

            return new PageImpl<>(
                    productosFiltrados.subList(inicio, fin),
                    pageable,
                    productosFiltrados.size()
            );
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
        prepararProductoParaPersistir(producto);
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
        producto.setCondicionBateria(productoActualizado.getCondicionBateria());
        producto.setStock(productoActualizado.getStock());
        producto.setOrigenProducto(productoActualizado.getOrigenProducto());
        producto.setVarianteProducto(productoActualizado.getVarianteProducto());
        producto.setPrecioCostoUsd(productoActualizado.getPrecioCostoUsd());
        producto.setPrecioCostoPesos(productoActualizado.getPrecioCostoPesos());
        producto.setPrecioVentaPesos(productoActualizado.getPrecioVentaPesos());
        producto.setFechaIngreso(productoActualizado.getFechaIngreso());
        producto.setTipoAccesorio(productoActualizado.getTipoAccesorio());
        producto.setVendedor(productoActualizado.getVendedor());
        prepararProductoParaPersistir(producto);

        return productoRepository.save(producto);
    }

    private void prepararProductoParaPersistir(Producto producto) {
        if (producto.getVendedor() == null || producto.getVendedor().getId() == null) {
            producto.setVendedor(null);
        }
    }

    @Override
    public int unificarDuplicados() {
        Map<String, List<Producto>> grupos = new LinkedHashMap<>();

        productoRepository.findByStockGreaterThan(0)
                .stream()
                .filter(producto -> producto.getVentaOrigenCanje() == null)
                .filter(producto -> Objects.equals(producto.getOrigenProducto(), OrigenProducto.COMPRA))
                .forEach(producto -> grupos
                        .computeIfAbsent(claveProductoUnificable(producto), clave -> new ArrayList<>())
                        .add(producto));

        int duplicadosUnificados = 0;

        for (List<Producto> grupo : grupos.values()) {
            if (grupo.size() < 2) continue;

            grupo.sort(Comparator.comparing(Producto::getId));
            Producto principal = elegirProductoPrincipal(grupo);
            int stockTotal = principal.getStock() != null ? principal.getStock() : 0;
            BigDecimal costoUsdMasAlto = principal.getPrecioCostoUsd();
            BigDecimal costoMasAlto = principal.getPrecioCostoPesos();
            List<Producto> paraEliminar = new ArrayList<>();

            for (Producto producto : grupo) {
                if (Objects.equals(producto.getId(), principal.getId())) continue;

                if (detalleVentaRepository.countByProductoId(producto.getId()) == 0) {
                    stockTotal += producto.getStock() != null ? producto.getStock() : 0;
                    costoUsdMasAlto = mayorCosto(costoUsdMasAlto, producto.getPrecioCostoUsd());
                    costoMasAlto = mayorCosto(costoMasAlto, producto.getPrecioCostoPesos());
                    paraEliminar.add(producto);
                }
            }

            if (paraEliminar.isEmpty()) continue;

            principal.setStock(stockTotal);
            principal.setPrecioCostoUsd(costoUsdMasAlto);
            principal.setPrecioCostoPesos(costoMasAlto);
            productoRepository.save(principal);
            productoRepository.deleteAll(paraEliminar);
            duplicadosUnificados += paraEliminar.size();
        }

        return duplicadosUnificados;
    }

    private Producto elegirProductoPrincipal(List<Producto> grupo) {
        return grupo.stream()
                .filter(producto -> detalleVentaRepository.countByProductoId(producto.getId()) > 0)
                .findFirst()
                .orElse(grupo.get(0));
    }

    private String claveProductoUnificable(Producto producto) {
        return String.join("|",
                valor(producto.getCategoria()),
                valor(producto.getNombre()),
                valor(producto.getMarca()),
                valor(producto.getModelo()),
                valor(producto.getCapacidad()),
                valor(producto.getColor()),
                valor(producto.getEstadoProducto()),
                valor(producto.getCondicionBateria()),
                valor(producto.getOrigenProducto()),
                valor(producto.getVarianteProducto()),
                valor(producto.getTipoAccesorio()),
                valor(producto.getPrecioVentaPesos()),
                valor(producto.getVendedor() != null ? producto.getVendedor().getId() : null)
        );
    }

    private String valor(Object valor) {
        if (valor == null) return "";
        if (valor instanceof BigDecimal decimal) {
            return decimal.stripTrailingZeros().toPlainString();
        }
        return String.valueOf(valor).trim().toLowerCase();
    }

    private BigDecimal mayorCosto(BigDecimal actual, BigDecimal otro) {
        if (actual == null) return otro;
        if (otro == null) return actual;
        return actual.compareTo(otro) >= 0 ? actual : otro;
    }

    // ELIMINAR
    @Override
    public void eliminarProducto(Long id) {

        Producto producto = buscarPorId(id);

        productoRepository.delete(producto);
    }
}
