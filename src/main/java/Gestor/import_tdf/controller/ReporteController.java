package Gestor.import_tdf.controller;

import Gestor.import_tdf.dto.ReporteResumenDTO;
import Gestor.import_tdf.enums.TipoPeriodo;
import Gestor.import_tdf.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reportes")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping("/resumen")
    public ReporteResumenDTO obtenerResumen(@RequestParam TipoPeriodo tipo) {
        return reporteService.obtenerResumen(tipo);
    }
}
