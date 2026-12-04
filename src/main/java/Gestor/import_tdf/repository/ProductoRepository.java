package Gestor.import_tdf.repository;

import Gestor.import_tdf.entity.Producto;
import Gestor.import_tdf.enums.CategoriaProducto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Para el selector de ventas (autocompletado)
    List<Producto> findByStockGreaterThan(Integer stock);

    // Para la pantalla de productos (paginada)
    Page<Producto> findByStockGreaterThan(Integer stock, Pageable pageable);

    List<Producto> findByCompraOrigenId(Long compraOrigenId);

    @Query("""
    SELECT p
    FROM Producto p
    WHERE p.stock > 0
    AND (
        LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(p.modelo) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(p.capacidad) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(p.color) LIKE LOWER(CONCAT('%', :texto, '%'))
    )
    ORDER BY p.nombre
""")
    List<Producto> buscarProductosConStock(String texto);


    @Query("""
    SELECT p
    FROM Producto p
    WHERE p.stock > 0
    AND (:categoria IS NULL OR p.categoria = :categoria)
    AND (:vendedorId IS NULL OR p.vendedor.id = :vendedorId)
    AND (
        :busqueda IS NULL
        OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
        OR LOWER(p.modelo) LIKE LOWER(CONCAT('%', :busqueda, '%'))
        OR LOWER(p.capacidad) LIKE LOWER(CONCAT('%', :busqueda, '%'))
        OR LOWER(p.color) LIKE LOWER(CONCAT('%', :busqueda, '%'))
        OR LOWER(p.tipoAccesorio) LIKE LOWER(CONCAT('%', :busqueda, '%'))
        OR LOWER(CAST(p.varianteProducto AS string)) LIKE LOWER(CONCAT('%', :busqueda, '%'))
    )
    ORDER BY p.id DESC
""")
    Page<Producto> buscarProductosConFiltros(
            String busqueda,
            CategoriaProducto categoria,
            Long vendedorId,
            Pageable pageable
    );

    @Query("""
        SELECT COALESCE(SUM(p.precioCostoPesos * p.stock), 0)
        FROM Producto p
        WHERE p.stock > 0
        AND p.precioCostoPesos IS NOT NULL
        """)
    BigDecimal sumarCapitalInvertidoEnStock();

    @Query("""
        SELECT COALESCE(SUM(p.precioCostoPesos * p.stock), 0)
        FROM Producto p
        WHERE p.stock > 0
        AND p.precioCostoPesos IS NOT NULL
        AND p.vendedor.id = :vendedorId
        """)
    BigDecimal sumarCapitalInvertidoEnStockPorVendedor(Long vendedorId);

    @Query("""
        SELECT COALESCE(SUM(p.precioCostoPesos * p.stock), 0)
        FROM Producto p
        WHERE p.stock > 0
        AND p.precioCostoPesos IS NOT NULL
        AND p.categoria = :categoria
        """)
    BigDecimal sumarCapitalInvertidoEnStockPorCategoria(CategoriaProducto categoria);

    @Query("""
        SELECT COALESCE(SUM(p.precioCostoPesos * p.stock), 0)
        FROM Producto p
        WHERE p.stock > 0
        AND p.precioCostoPesos IS NOT NULL
        AND p.categoria = :categoria
        AND p.vendedor.id = :vendedorId
        """)
    BigDecimal sumarCapitalInvertidoEnStockPorCategoriaYVendedor(
            CategoriaProducto categoria,
            Long vendedorId
    );

}
