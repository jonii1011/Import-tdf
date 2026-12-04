package Gestor.import_tdf.repository;

import Gestor.import_tdf.entity.DetalleVenta;
import Gestor.import_tdf.dto.ReporteProductoVendedorDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    long countByProductoId(Long productoId);

    @Query("""
        SELECT new Gestor.import_tdf.dto.ReporteProductoVendedorDTO(
            p.nombre,
            p.modelo,
            p.varianteProducto,
            p.capacidad,
            p.tipoAccesorio,
            v.fecha,
            COUNT(d.id),
            COALESCE(SUM(d.precioVentaPesos), 0),
            COALESCE(SUM(d.gananciaPesos), 0)
        )
        FROM DetalleVenta d
        JOIN d.producto p
        JOIN d.venta v
        WHERE v.fecha BETWEEN :fechaInicio AND :fechaFin
        AND v.vendedor.id = :vendedorId
        AND d.precioVentaPesos > 0
        GROUP BY p.nombre, p.modelo, p.varianteProducto, p.capacidad, p.tipoAccesorio, v.fecha
        ORDER BY v.fecha DESC, COUNT(d.id) DESC, p.nombre, p.modelo
        """)
    List<ReporteProductoVendedorDTO> obtenerProductosPorVendedor(
            LocalDate fechaInicio,
            LocalDate fechaFin,
            Long vendedorId
    );
}
