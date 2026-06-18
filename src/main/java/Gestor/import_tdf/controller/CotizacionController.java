package Gestor.import_tdf.controller;

import Gestor.import_tdf.entity.Cotizacion;
import Gestor.import_tdf.service.CotizacionService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/cotizaciones")
public class CotizacionController {

    private final CotizacionService cotizacionService;

    public CotizacionController(CotizacionService cotizacionService) {
        this.cotizacionService = cotizacionService;
    }

    @GetMapping("/actual")
    public Cotizacion obtenerActual() {
        return cotizacionService.obtenerCotizacionActual();
    }
}
