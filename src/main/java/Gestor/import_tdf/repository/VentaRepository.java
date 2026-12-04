package Gestor.import_tdf.repository;

import Gestor.import_tdf.dto.ProductoVendidoDTO;
import Gestor.import_tdf.entity.Venta;
import Gestor.import_tdf.enums.CategoriaProducto;
import Gestor.import_tdf.enums.MetodoPago;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {

    @Query("""
        SELECT new Gestor.import_tdf.dto.ProductoVendidoDTO(
            MIN(p.id), p.nombre, p.modelo, p.varianteProducto, p.capacidad, p.tipoAccesorio, COUNT(d.id))
        FROM DetalleVenta d JOIN d.producto p JOIN d.venta v
        WHERE v.fecha BETWEEN :inicio AND :fin
        AND d.precioVentaPesos > 0
        AND (:categoria IS NULL OR p.categoria = :categoria)
        GROUP BY p.nombre, p.modelo, p.varianteProducto, p.capacidad, p.tipoAccesorio
        """)
    List<ProductoVendidoDTO> contarProductosParaRanking(LocalDate inicio, LocalDate fin, CategoriaProducto categoria);

    @Query("""
        SELECT new Gestor.import_tdf.dto.ProductoVendidoDTO(
            MIN(d.id), d.nombre, d.modelo, d.varianteProducto, d.capacidad, d.tipoAccesorio, SUM(d.cantidad))
        FROM DetalleCompraProveedor d, Venta v
        WHERE d.ventaGananciaPedidoId = v.id
        AND d.aPedido = true AND d.gananciaPedidoRegistrada = true
        AND v.fecha BETWEEN :inicio AND :fin
        AND (:categoria IS NULL OR d.categoria = :categoria)
        GROUP BY d.nombre, d.modelo, d.varianteProducto, d.capacidad, d.tipoAccesorio
        """)
    List<ProductoVendidoDTO> contarPedidosParaRanking(LocalDate inicio, LocalDate fin, CategoriaProducto categoria);

    Long countByFecha(LocalDate fecha);

    Page<Venta> findAllByOrderByFechaDescIdDesc(Pageable pageable);

    List<Venta> findByClienteIdOrderByFechaDescIdDesc(Long clienteId);

    Long countByClienteId(Long clienteId);

    @Query("""
        SELECT COALESCE(SUM(v.totalVentaPesos), 0)
        FROM Venta v WHERE v.cliente.id = :clienteId
        """)
    BigDecimal sumarIngresosPorCliente(Long clienteId);

    @Query("""
        SELECT v FROM Venta v
        WHERE (:busqueda IS NULL
            OR LOWER(v.cliente.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(v.cliente.Apellido) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(v.vendedor.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(v.observacion) LIKE LOWER(CONCAT('%', :busqueda, '%')))
        AND (:fechaDesde IS NULL OR v.fecha >= :fechaDesde)
        AND (:fechaHasta IS NULL OR v.fecha <= :fechaHasta)
        AND (:vendedorId IS NULL OR v.vendedor.id = :vendedorId)
        AND (:metodoPago IS NULL
            OR EXISTS (
                SELECT p.id FROM PagoVenta p
                WHERE p.venta = v AND p.metodoPago = :metodoPago
            )
            OR (:metodoPago = Gestor.import_tdf.enums.MetodoPago.PLAN_CANJE
                AND v.productosCanje IS NOT EMPTY)
        )
        ORDER BY v.fecha DESC, v.id DESC
        """)
    Page<Venta> buscarVentas(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long vendedorId,
            MetodoPago metodoPago,
            Pageable pageable
    );

    @Query("""
            SELECT COALESCE(SUM(v.totalVentaPesos), 0)
            FROM Venta v
            WHERE v.fecha = :fecha
            """)
    BigDecimal sumarIngresosDelDia(LocalDate fecha);

    @Query("""
            SELECT COALESCE(SUM(v.gananciaTotalPesos), 0)
            FROM Venta v
            WHERE v.fecha = :fecha
            """)
    BigDecimal sumarGananciasDelDia(LocalDate fecha);

    @Query("""
            SELECT COUNT(d)
            FROM DetalleVenta d
            JOIN d.venta v
            WHERE v.fecha = :fecha
            AND d.precioVentaPesos > 0
            """)
    Long contarProductosVendidosDelDia(LocalDate fecha);

    @Query("""
        SELECT COUNT(v)
        FROM Venta v
        WHERE v.fecha = :fecha
        AND v.vendedor.id = :vendedorId
        """)
    Long contarVentasDelDiaPorVendedor(LocalDate fecha, Long vendedorId);

    @Query("""
        SELECT COALESCE(SUM(v.totalVentaPesos), 0)
        FROM Venta v
        WHERE v.fecha = :fecha
        AND v.vendedor.id = :vendedorId
        """)
    BigDecimal sumarIngresosDelDiaPorVendedor(LocalDate fecha, Long vendedorId);

    @Query("""
        SELECT COALESCE(SUM(v.gananciaTotalPesos), 0)
        FROM Venta v
        WHERE v.fecha = :fecha
        AND v.vendedor.id = :vendedorId
        """)
    BigDecimal sumarGananciasDelDiaPorVendedor(LocalDate fecha, Long vendedorId);

    @Query("""
        SELECT COUNT(d)
        FROM DetalleVenta d
        JOIN d.venta v
        WHERE v.fecha = :fecha
        AND v.vendedor.id = :vendedorId
        AND d.precioVentaPesos > 0
        """)
    Long contarProductosVendidosDelDiaPorVendedor(LocalDate fecha, Long vendedorId);

    @Query("""
        SELECT COUNT(v)
        FROM Venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        """)
    Long contarVentasEntreFechas(LocalDate fechaInicio, LocalDate fechaFin);

    @Query("""
        SELECT COALESCE(SUM(v.totalVentaPesos), 0)
        FROM Venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        """)
    BigDecimal sumarIngresosEntreFechas(LocalDate fechaInicio, LocalDate fechaFin);

    @Query("""
        SELECT COALESCE(SUM(v.gananciaTotalPesos), 0)
        FROM Venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        """)
    BigDecimal sumarGananciasEntreFechas(LocalDate fechaInicio, LocalDate fechaFin);

    @Query("""
        SELECT COUNT(d)
        FROM DetalleVenta d
        JOIN d.venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        AND d.precioVentaPesos > 0
        """)
    Long contarProductosVendidosEntreFechas(LocalDate fechaInicio, LocalDate fechaFin);

    @Query("""
        SELECT COUNT(d)
        FROM DetalleVenta d
        WHERE d.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND d.producto.categoria = :categoria
        AND d.precioVentaPesos > 0
        """)
    Long contarProductosVendidosEntreFechasPorCategoria(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            CategoriaProducto categoria
    );

    @Query("""
        SELECT COUNT(DISTINCT d.venta.id) FROM DetalleVenta d
        WHERE d.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND d.producto.categoria = :categoria
        """)
    Long contarVentasEntreFechasPorCategoria(
            LocalDate fechaInicio, LocalDate fechaFin, CategoriaProducto categoria);

    @Query("""
        SELECT COALESCE(SUM(d.precioVentaPesos), 0) FROM DetalleVenta d
        WHERE d.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND d.producto.categoria = :categoria
        """)
    BigDecimal sumarIngresosEntreFechasPorCategoria(
            LocalDate fechaInicio, LocalDate fechaFin, CategoriaProducto categoria);

    @Query("""
        SELECT COALESCE(SUM(d.gananciaPesos), 0)
        FROM DetalleVenta d
        WHERE d.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND d.producto.categoria = :categoria
        """)
    BigDecimal sumarGananciasEntreFechasPorCategoria(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            CategoriaProducto categoria
    );

    @Query("""
        SELECT COUNT(DISTINCT d.venta.id) FROM DetalleVenta d
        WHERE d.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND d.producto.categoria = :categoria AND d.venta.vendedor.id = :vendedorId
        """)
    Long contarVentasEntreFechasPorCategoriaYVendedor(
            LocalDate fechaInicio, LocalDate fechaFin, CategoriaProducto categoria, Long vendedorId);

    @Query("""
        SELECT COUNT(d) FROM DetalleVenta d
        WHERE d.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND d.producto.categoria = :categoria AND d.venta.vendedor.id = :vendedorId
        AND d.precioVentaPesos > 0
        """)
    Long contarProductosEntreFechasPorCategoriaYVendedor(
            LocalDate fechaInicio, LocalDate fechaFin, CategoriaProducto categoria, Long vendedorId);

    @Query("""
        SELECT COALESCE(SUM(d.precioVentaPesos), 0) FROM DetalleVenta d
        WHERE d.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND d.producto.categoria = :categoria AND d.venta.vendedor.id = :vendedorId
        """)
    BigDecimal sumarIngresosEntreFechasPorCategoriaYVendedor(
            LocalDate fechaInicio, LocalDate fechaFin, CategoriaProducto categoria, Long vendedorId);

    @Query("""
        SELECT COALESCE(SUM(d.gananciaPesos), 0) FROM DetalleVenta d
        WHERE d.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND d.producto.categoria = :categoria AND d.venta.vendedor.id = :vendedorId
        """)
    BigDecimal sumarGananciasEntreFechasPorCategoriaYVendedor(
            LocalDate fechaInicio, LocalDate fechaFin, CategoriaProducto categoria, Long vendedorId);

    @Query("""
        SELECT COUNT(v)
        FROM Venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        AND v.vendedor.id = :vendedorId
        """)
    Long contarVentasEntreFechasPorVendedor(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Long vendedorId
    );

    @Query("""
        SELECT COALESCE(SUM(v.totalVentaPesos), 0)
        FROM Venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        AND v.vendedor.id = :vendedorId
        """)
    BigDecimal sumarIngresosEntreFechasPorVendedor(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Long vendedorId
    );

    @Query("""
        SELECT COALESCE(SUM(v.gananciaTotalPesos), 0)
        FROM Venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        AND v.vendedor.id = :vendedorId
        """)
    BigDecimal sumarGananciasEntreFechasPorVendedor(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Long vendedorId
    );

    @Query("""
        SELECT COUNT(d)
        FROM DetalleVenta d
        JOIN d.venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        AND v.vendedor.id = :vendedorId
        AND d.precioVentaPesos > 0
        """)
    Long contarProductosVendidosEntreFechasPorVendedor(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Long vendedorId
    );

    @Query("""
    SELECT new Gestor.import_tdf.dto.ProductoVendidoDTO(
        MIN(p.id),
        p.nombre,
        p.modelo,
        p.varianteProducto,
        p.capacidad,
        p.tipoAccesorio,
        COUNT(d.id)
    )
    FROM DetalleVenta d
    JOIN d.producto p
    JOIN d.venta v
    WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
    AND d.precioVentaPesos > 0
    GROUP BY p.nombre, p.modelo, p.varianteProducto, p.capacidad, p.tipoAccesorio
    ORDER BY COUNT(d.id) DESC
    LIMIT 10
""")
    List<ProductoVendidoDTO> obtenerTopProductosVendidos(
            LocalDate fechaInicio,
            LocalDate fechaFin
    );

    @Query("""
        SELECT new Gestor.import_tdf.dto.ProductoVendidoDTO(
            MIN(p.id), p.nombre, p.modelo, p.varianteProducto, p.capacidad, p.tipoAccesorio, COUNT(d.id)
        )
        FROM DetalleVenta d
        JOIN d.producto p
        JOIN d.venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        AND p.categoria = :categoria
        AND d.precioVentaPesos > 0
        GROUP BY p.nombre, p.modelo, p.varianteProducto, p.capacidad, p.tipoAccesorio
        ORDER BY COUNT(d.id) DESC
        LIMIT 10
        """)
    List<ProductoVendidoDTO> obtenerTopProductosVendidosPorCategoria(
            LocalDate fechaInicio, LocalDate fechaFin, CategoriaProducto categoria
    );

}
