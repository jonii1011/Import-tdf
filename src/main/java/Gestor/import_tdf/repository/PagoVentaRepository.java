package Gestor.import_tdf.repository;

import Gestor.import_tdf.entity.PagoVenta;
import Gestor.import_tdf.enums.CategoriaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface PagoVentaRepository extends JpaRepository<PagoVenta, Long> {

    @Query("""
        SELECT COALESCE(SUM(p.montoConvertidoPesos), 0)
        FROM PagoVenta p
        WHERE p.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        """)
    BigDecimal sumarIngresosRealesEntreFechas(
            LocalDate fechaInicio,
            LocalDate fechaFin
    );

    @Query("""
        SELECT COALESCE(SUM(p.montoConvertidoPesos), 0)
        FROM PagoVenta p
        WHERE p.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND p.venta.vendedor.id = :vendedorId
        """)
    BigDecimal sumarIngresosRealesEntreFechasPorVendedor(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Long vendedorId
    );

    @Query("""
        SELECT COALESCE(SUM(p.montoConvertidoPesos), 0)
        FROM PagoVenta p
        WHERE p.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND EXISTS (
            SELECT d.id
            FROM DetalleVenta d
            WHERE d.venta = p.venta
            AND d.producto.categoria = :categoria
            AND d.precioVentaPesos > 0
        )
        """)
    BigDecimal sumarIngresosRealesEntreFechasPorCategoria(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            CategoriaProducto categoria
    );

    @Query("""
        SELECT COALESCE(SUM(p.montoConvertidoPesos), 0)
        FROM PagoVenta p
        WHERE p.venta.fecha BETWEEN :fechaInicio AND :fechaFin
        AND p.venta.vendedor.id = :vendedorId
        AND EXISTS (
            SELECT d.id
            FROM DetalleVenta d
            WHERE d.venta = p.venta
            AND d.producto.categoria = :categoria
            AND d.precioVentaPesos > 0
        )
        """)
    BigDecimal sumarIngresosRealesEntreFechasPorCategoriaYVendedor(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            CategoriaProducto categoria,
            Long vendedorId
    );
}
