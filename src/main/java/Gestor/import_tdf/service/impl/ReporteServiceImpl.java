package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.dto.ReporteGeneralDTO;
import Gestor.import_tdf.dto.ReporteResumenDTO;
import Gestor.import_tdf.dto.ReporteVendedorDTO;
import Gestor.import_tdf.entity.Vendedor;
import Gestor.import_tdf.enums.TipoPeriodo;
import Gestor.import_tdf.repository.GastoNegocioRepository;
import Gestor.import_tdf.repository.VendedorRepository;
import Gestor.import_tdf.repository.VentaRepository;
import Gestor.import_tdf.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReporteServiceImpl implements ReporteService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private GastoNegocioRepository gastoNegocioRepository;

    @Autowired
    private VendedorRepository vendedorRepository;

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

    @Override
    public ReporteGeneralDTO obtenerReporteGeneral(
            TipoPeriodo tipoPeriodo,
            Integer mes,
            Integer anio
    ) {
        LocalDate[] fechas = calcularFechas(tipoPeriodo, mes, anio);

        LocalDate fechaInicio = fechas[0];
        LocalDate fechaFin = fechas[1];

        Long cantidadVentas =
                ventaRepository.contarVentasEntreFechas(fechaInicio, fechaFin);

        BigDecimal ingresosTotales =
                ventaRepository.sumarIngresosEntreFechas(fechaInicio, fechaFin);

        BigDecimal gananciaBruta =
                ventaRepository.sumarGananciasEntreFechas(fechaInicio, fechaFin);

        BigDecimal gastosTotales;

        if (tipoPeriodo == TipoPeriodo.MES) {
            int mesUsado = mes != null ? mes : LocalDate.now().getMonthValue();
            int anioUsado = anio != null ? anio : LocalDate.now().getYear();

            gastosTotales = gastoNegocioRepository.sumarGastosPorPeriodo(
                    mesUsado,
                    anioUsado
            );
        } else {
            gastosTotales = gastoNegocioRepository.sumarGastosEntreFechas(
                    fechaInicio,
                    fechaFin
            );
        }

        BigDecimal gananciaNeta =
                gananciaBruta.subtract(gastosTotales);

        return new ReporteGeneralDTO(
                cantidadVentas,
                ingresosTotales,
                gananciaBruta,
                gastosTotales,
                gananciaNeta
        );
    }

    @Override
    public List<ReporteVendedorDTO> obtenerReportePorVendedor(
            TipoPeriodo tipoPeriodo,
            Integer mes,
            Integer anio
    ) {
        LocalDate[] fechas = calcularFechas(tipoPeriodo, mes, anio);

        LocalDate fechaInicio = fechas[0];
        LocalDate fechaFin = fechas[1];

        List<ReporteVendedorDTO> reportes = new ArrayList<>();

        List<Vendedor> vendedores = vendedorRepository.findAll();

        for (Vendedor vendedor : vendedores) {

            Long cantidadVentas =
                    ventaRepository.contarVentasEntreFechasPorVendedor(
                            fechaInicio,
                            fechaFin,
                            vendedor.getId()
                    );

            Long productosVendidos =
                    ventaRepository.contarProductosVendidosEntreFechasPorVendedor(
                            fechaInicio,
                            fechaFin,
                            vendedor.getId()
                    );

            BigDecimal ingresosTotales =
                    ventaRepository.sumarIngresosEntreFechasPorVendedor(
                            fechaInicio,
                            fechaFin,
                            vendedor.getId()
                    );

            BigDecimal gananciaBruta =
                    ventaRepository.sumarGananciasEntreFechasPorVendedor(
                            fechaInicio,
                            fechaFin,
                            vendedor.getId()
                    );

            BigDecimal gastosAsignados;

            if (tipoPeriodo == TipoPeriodo.MES) {
                int mesUsado = mes != null ? mes : LocalDate.now().getMonthValue();
                int anioUsado = anio != null ? anio : LocalDate.now().getYear();

                gastosAsignados = gastoNegocioRepository.sumarGastosPorPeriodoYVendedor(
                        mesUsado,
                        anioUsado,
                        vendedor.getId()
                );
            } else {
                gastosAsignados = gastoNegocioRepository.sumarGastosEntreFechasPorVendedor(
                        fechaInicio,
                        fechaFin,
                        vendedor.getId()
                );
            }

            BigDecimal gananciaNeta =
                    gananciaBruta.subtract(gastosAsignados);

            ReporteVendedorDTO dto = new ReporteVendedorDTO(
                    vendedor.getId(),
                    vendedor.getNombre(),
                    cantidadVentas,
                    productosVendidos,
                    ingresosTotales,
                    gananciaBruta,
                    gastosAsignados,
                    gananciaNeta
            );

            reportes.add(dto);
        }

        return reportes;
    }

    private LocalDate[] calcularFechas(
            TipoPeriodo tipoPeriodo,
            Integer mes,
            Integer anio
    ) {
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
            int mesUsado = mes != null ? mes : fechaActual.getMonthValue();
            int anioUsado = anio != null ? anio : fechaActual.getYear();

            fechaInicio = LocalDate.of(anioUsado, mesUsado, 1);
            fechaFin = fechaInicio.withDayOfMonth(fechaInicio.lengthOfMonth());
        }

        return new LocalDate[]{fechaInicio, fechaFin};
    }
}