package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.dto.ReporteResumenDTO;
import Gestor.import_tdf.enums.TipoPeriodo;
import Gestor.import_tdf.repository.GastoNegocioRepository;
import Gestor.import_tdf.repository.VentaRepository;
import Gestor.import_tdf.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;

@Service
public class ReporteServiceImpl implements ReporteService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private GastoNegocioRepository gastoNegocioRepository;

    @Override
    public ReporteResumenDTO obtenerResumen(TipoPeriodo tipoPeriodo) {

        LocalDate fechaActual = LocalDate.now();

        LocalDate fechaInicio;
        LocalDate fechaFin;

        if (tipoPeriodo == TipoPeriodo.DIA) {
            fechaInicio = fechaActual;
            fechaFin = fechaActual;
        } else if (tipoPeriodo == TipoPeriodo.SEMANA) {
            fechaInicio = fechaActual.with(DayOfWeek.MONDAY);
            fechaFin = fechaActual.with(DayOfWeek.SUNDAY);
        } else {
            fechaInicio = fechaActual.withDayOfMonth(1);
            fechaFin = fechaActual.withDayOfMonth(fechaActual.lengthOfMonth());
        }

        BigDecimal ingresosTotales = ventaRepository.sumarIngresosEntreFechas(fechaInicio, fechaFin);
        BigDecimal gananciaBruta = ventaRepository.sumarGananciasEntreFechas(fechaInicio, fechaFin);
        BigDecimal gastosTotales = gastoNegocioRepository.sumarGastosEntreFechas(fechaInicio, fechaFin);

        BigDecimal gananciaReal = gananciaBruta.subtract(gastosTotales);

        return new ReporteResumenDTO(
                ingresosTotales,
                gananciaBruta,
                gastosTotales,
                gananciaReal
        );
    }
}