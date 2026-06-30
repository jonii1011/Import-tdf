package Gestor.import_tdf.service;

import Gestor.import_tdf.dto.CrearVentaRequest;
import Gestor.import_tdf.entity.Venta;
import org.springframework.data.domain.Page;

import java.util.List;

public interface VentaService {
    Page<Venta> listarVentas(int page, int size);

    Venta buscarPorId(Long id);

    Venta crearVenta(CrearVentaRequest request);
}
