package Gestor.import_tdf.controller;

import Gestor.import_tdf.dto.ReporteGeneralDTO;
import Gestor.import_tdf.dto.ReporteResumenDTO;
import Gestor.import_tdf.dto.ReporteVendedorDTO;
import Gestor.import_tdf.enums.TipoPeriodo;
import Gestor.import_tdf.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reportes")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping("/resumen")
    public ReporteResumenDTO obtenerResumen(@RequestParam TipoPeriodo tipo) {
        return reporteService.obtenerResumen(tipo);
    }

    @GetMapping("/general")
    public ReporteGeneralDTO obtenerReporteGeneral(
            @RequestParam TipoPeriodo tipo,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio
    ) {
        return reporteService.obtenerReporteGeneral(tipo, mes, anio);
    }

    @GetMapping("/vendedores")
    public List<ReporteVendedorDTO> obtenerReportePorVendedor(
            @RequestParam TipoPeriodo tipo,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio
    ) {
        return reporteService.obtenerReportePorVendedor(tipo, mes, anio);
    }
}
