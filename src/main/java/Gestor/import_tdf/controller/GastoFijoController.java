package Gestor.import_tdf.controller;

import Gestor.import_tdf.entity.GastoFijo;
import Gestor.import_tdf.entity.GastoNegocio;
import Gestor.import_tdf.service.GastoFijoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/gastos-fijos")
public class GastoFijoController {

    private final GastoFijoService gastoFijoService;

    public GastoFijoController(GastoFijoService gastoFijoService) {
        this.gastoFijoService = gastoFijoService;
    }

    @GetMapping
    public List<GastoFijo> listarGastosFijos() {
        return gastoFijoService.listarGastosFijos();
    }

    @PostMapping
    public GastoFijo guardarGastoFijo(@RequestBody GastoFijo gastoFijo) {
        return gastoFijoService.guardarGastoFijo(gastoFijo);
    }

    @PostMapping("/generar")
    public List<GastoNegocio> generarGastosFijosDelMes(
            @RequestParam Integer mes,
            @RequestParam Integer anio
    ) {
        return gastoFijoService.generarGastosFijosDelMes(mes, anio);
    }

    @DeleteMapping("/{id}")
    public void eliminarGastoFijo(@PathVariable Long id) {
        gastoFijoService.eliminarGastoFijo(id);
    }
}
