package Gestor.import_tdf.service;

import Gestor.import_tdf.entity.Producto;
import Gestor.import_tdf.enums.CategoriaProducto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductoService {

    Page<Producto> listarProductosPaginados(int page, int size);

    Page<Producto> listarProductosConStockPaginados(int page, int size);

    List<Producto> buscarProductosConStock(String texto);

    Page<Producto> listarProductosConStockFiltrados(int page,
                                                    int size,
                                                    String busqueda,
                                                    CategoriaProducto categoria,
                                                    Long vendedorId);

    Producto buscarPorId(Long id);

    Producto guardarProducto(Producto producto);

    Producto actualizarProducto(Long id, Producto producto);

    int unificarDuplicados();

    void eliminarProducto(Long id);
}
