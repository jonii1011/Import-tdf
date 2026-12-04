package Gestor.import_tdf.service;

import Gestor.import_tdf.dto.CrearVentaRequest;
import Gestor.import_tdf.dto.VentaResumenDTO;
import Gestor.import_tdf.entity.Venta;
import org.springframework.data.domain.Page;

import java.util.List;
import java.time.LocalDate;
import Gestor.import_tdf.enums.MetodoPago;

public interface VentaService {
    Page<VentaResumenDTO> listarVentas(
            int page, int size, String busqueda, LocalDate fechaDesde,
            LocalDate fechaHasta, Long vendedorId, MetodoPago metodoPago
    );

    Venta buscarPorId(Long id);

    Venta crearVenta(CrearVentaRequest request);

    void eliminarVenta(Long id);
}
