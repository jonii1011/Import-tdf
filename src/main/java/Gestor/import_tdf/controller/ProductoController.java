package Gestor.import_tdf.controller;

import Gestor.import_tdf.entity.Producto;
import Gestor.import_tdf.enums.CategoriaProducto;
import Gestor.import_tdf.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    // LISTAR TODOS
    @GetMapping
    public Page<Producto> listarProductos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return productoService.listarProductosPaginados(page, size);
    }

    @GetMapping("/stock")
    public Page<Producto> obtenerProductosEnStock(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) CategoriaProducto categoria,
            @RequestParam(required = false) Long vendedorId
    ) {
        return productoService.listarProductosConStockFiltrados(
                page,
                size,
                busqueda,
                categoria,
                vendedorId
        );
    }

    @GetMapping("/buscar")
    public List<Producto> buscarProductos(
            @RequestParam String texto
    ) {
        return productoService.buscarProductosConStock(texto);
    }

    // BUSCAR POR ID
    @GetMapping("/{id}")
    public Producto buscarPorId(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }

    // CREAR
    @PostMapping
    public Producto guardarProducto(@RequestBody Producto producto) {
        return productoService.guardarProducto(producto);
    }

    // ACTUALIZAR
    @PutMapping("/{id}")
    public Producto actualizarProducto(
            @PathVariable Long id,
            @RequestBody Producto producto
    ) {
        return productoService.actualizarProducto(id, producto);
    }

    @PostMapping("/unificar-duplicados")
    public ResponseEntity<Integer> unificarDuplicados() {
        return ResponseEntity.ok(productoService.unificarDuplicados());
    }

    // ELIMINAR
    @DeleteMapping("/{id}")
    public void eliminarProducto(@PathVariable Long id) {
        productoService.eliminarProducto(id);
    }
}
