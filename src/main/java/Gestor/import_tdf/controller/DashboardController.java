package Gestor.import_tdf.controller;

import Gestor.import_tdf.dto.DashboardGeneralDTO;
import Gestor.import_tdf.dto.ProductoVendidoDTO;
import Gestor.import_tdf.dto.VentaMensualDTO;
import Gestor.import_tdf.enums.TipoPeriodo;
import Gestor.import_tdf.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/resumen")
    public DashboardGeneralDTO obtenerResumenDelDia(@RequestParam TipoPeriodo tipo) {
        return dashboardService.obtenerResumenDelDia(tipo);
    }

    @GetMapping("/resumen-mensual")
    public DashboardGeneralDTO obtenerResumenMensual(
            @RequestParam Integer mes,
            @RequestParam Integer anio
    ) {
        return dashboardService.obtenerResumenMensual(mes, anio);
    }

    @GetMapping("/ventas-por-mes")
    public List<VentaMensualDTO> obtenerVentasPorMes(
            @RequestParam Integer anio
    ) {
        return dashboardService.obtenerVentasPorMes(anio);
    }

    @GetMapping("/ventas-iphone-por-mes")
    public List<VentaMensualDTO> obtenerVentasIphonePorMes(@RequestParam Integer anio) {
        return dashboardService.obtenerVentasIphonePorMes(anio);
    }

    @GetMapping("/top-productos")
    public List<ProductoVendidoDTO> obtenerTopProductosVendidos(
            @RequestParam TipoPeriodo tipo,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio
    ) {
        return dashboardService.obtenerTopProductosVendidos(tipo, mes, anio);
    }

    @GetMapping("/top-iphones")
    public List<ProductoVendidoDTO> obtenerTopIphonesVendidos(
            @RequestParam TipoPeriodo tipo,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio
    ) {
        return dashboardService.obtenerTopIphonesVendidos(tipo, mes, anio);
    }
}
