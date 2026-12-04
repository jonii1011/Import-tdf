package Gestor.import_tdf.controller;

import Gestor.import_tdf.dto.CrearVentaRequest;
import Gestor.import_tdf.dto.VentaResumenDTO;
import Gestor.import_tdf.entity.Venta;
import Gestor.import_tdf.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import Gestor.import_tdf.enums.MetodoPago;
import java.time.LocalDate;

@RestController
@RequestMapping("/ventas")
public class VentaController {

    @Autowired
    private VentaService ventaService;

    @GetMapping
    public Page<VentaResumenDTO> listarVentas(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) LocalDate fechaDesde,
            @RequestParam(required = false) LocalDate fechaHasta,
            @RequestParam(required = false) Long vendedorId,
            @RequestParam(required = false) MetodoPago metodoPago
    ) {
        return ventaService.listarVentas(
                page, size, busqueda, fechaDesde, fechaHasta, vendedorId, metodoPago
        );
    }

    @GetMapping("/{id}")
    public Venta buscarPorId(@PathVariable Long id) {
        return ventaService.buscarPorId(id);
    }

    @PostMapping
    public Venta crearVenta(@RequestBody CrearVentaRequest request) {
        return ventaService.crearVenta(request);
    }

    @DeleteMapping("/{id}")
    public void eliminarVenta(@PathVariable Long id) {
        ventaService.eliminarVenta(id);
    }
}
