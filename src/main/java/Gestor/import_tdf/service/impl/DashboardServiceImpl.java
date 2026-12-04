package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.dto.*;
import Gestor.import_tdf.entity.Vendedor;
import Gestor.import_tdf.enums.CategoriaProducto;
import Gestor.import_tdf.enums.TipoPeriodo;
import Gestor.import_tdf.repository.ProductoRepository;
import Gestor.import_tdf.repository.PagoVentaRepository;
import Gestor.import_tdf.repository.VendedorRepository;
import Gestor.import_tdf.repository.VentaRepository;
import Gestor.import_tdf.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private VendedorRepository vendedorRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private PagoVentaRepository pagoVentaRepository;

    @Override
    public DashboardGeneralDTO obtenerResumenDelDia(TipoPeriodo tipoPeriodo) {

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

        Long cantidadVentas = ventaRepository.contarVentasEntreFechas(fechaInicio, fechaFin);

        Long productosVendidos = ventaRepository.contarProductosVendidosEntreFechas(fechaInicio, fechaFin);

        BigDecimal ingresosTotales = pagoVentaRepository.sumarIngresosRealesEntreFechas(fechaInicio, fechaFin);

        BigDecimal gananciaTotal = ventaRepository.sumarGananciasEntreFechas(fechaInicio, fechaFin);

        DashboardResumenDTO totalNegocio = new DashboardResumenDTO(
                cantidadVentas,
                productosVendidos,
                ingresosTotales,
                gananciaTotal,
                productoRepository.sumarCapitalInvertidoEnStock()
        );

        DashboardIphoneDTO totalIphones = obtenerResumenIphones(fechaInicio, fechaFin);

        List<DashboardVendedorDTO> totalesPorVendedor = new ArrayList<>();

        List<Vendedor> vendedores = vendedorRepository.findAll();

        for (Vendedor vendedor : vendedores) {

            DashboardVendedorDTO vendedorDTO = new DashboardVendedorDTO(
                    vendedor.getId(),
                    vendedor.getNombre(),
                    ventaRepository.contarVentasEntreFechasPorVendedor(fechaInicio, fechaFin, vendedor.getId()),
                    ventaRepository.contarProductosVendidosEntreFechasPorVendedor(fechaInicio, fechaFin, vendedor.getId()),
                    pagoVentaRepository.sumarIngresosRealesEntreFechasPorVendedor(fechaInicio, fechaFin, vendedor.getId()),
                    ventaRepository.sumarGananciasEntreFechasPorVendedor(fechaInicio, fechaFin, vendedor.getId()),
                    productoRepository.sumarCapitalInvertidoEnStockPorVendedor(vendedor.getId())
            );

            totalesPorVendedor.add(vendedorDTO);
        }

        return new DashboardGeneralDTO(
                totalNegocio, totalIphones, totalesPorVendedor,
                obtenerResumenIphonesPorVendedor(fechaInicio, fechaFin)
        );
    }

    @Override
    public DashboardGeneralDTO obtenerResumenMensual(Integer mes, Integer anio) {

        LocalDate fechaInicio = LocalDate.of(anio, mes, 1);
        LocalDate fechaFin = fechaInicio.withDayOfMonth(fechaInicio.lengthOfMonth());

        Long cantidadVentas = ventaRepository.contarVentasEntreFechas(fechaInicio, fechaFin);
        Long productosVendidos = ventaRepository.contarProductosVendidosEntreFechas(fechaInicio, fechaFin);
        BigDecimal ingresosTotales = pagoVentaRepository.sumarIngresosRealesEntreFechas(fechaInicio, fechaFin);
        BigDecimal gananciaTotal = ventaRepository.sumarGananciasEntreFechas(fechaInicio, fechaFin);

        DashboardResumenDTO totalNegocio = new DashboardResumenDTO(
                cantidadVentas,
                productosVendidos,
                ingresosTotales,
                gananciaTotal,
                productoRepository.sumarCapitalInvertidoEnStock()
        );

        DashboardIphoneDTO totalIphones = obtenerResumenIphones(fechaInicio, fechaFin);

        List<DashboardVendedorDTO> totalesPorVendedor = new ArrayList<>();
        List<Vendedor> vendedores = vendedorRepository.findAll();

        for (Vendedor vendedor : vendedores) {

            DashboardVendedorDTO vendedorDTO = new DashboardVendedorDTO(
                    vendedor.getId(),
                    vendedor.getNombre(),
                    ventaRepository.contarVentasEntreFechasPorVendedor(fechaInicio, fechaFin, vendedor.getId()),
                    ventaRepository.contarProductosVendidosEntreFechasPorVendedor(fechaInicio, fechaFin, vendedor.getId()),
                    pagoVentaRepository.sumarIngresosRealesEntreFechasPorVendedor(fechaInicio, fechaFin, vendedor.getId()),
                    ventaRepository.sumarGananciasEntreFechasPorVendedor(fechaInicio, fechaFin, vendedor.getId()),
                    productoRepository.sumarCapitalInvertidoEnStockPorVendedor(vendedor.getId())
            );

            totalesPorVendedor.add(vendedorDTO);
        }

        return new DashboardGeneralDTO(
                totalNegocio, totalIphones, totalesPorVendedor,
                obtenerResumenIphonesPorVendedor(fechaInicio, fechaFin)
        );
    }

    private DashboardIphoneDTO obtenerResumenIphones(
            LocalDate fechaInicio,
            LocalDate fechaFin
    ) {
        Long cantidadVentas =
                ventaRepository.contarVentasEntreFechasPorCategoria(
                        fechaInicio, fechaFin, CategoriaProducto.IPHONE
                );

        Long cantidadVendida =
                ventaRepository.contarProductosVendidosEntreFechasPorCategoria(
                        fechaInicio,
                        fechaFin,
                        CategoriaProducto.IPHONE
                );

        BigDecimal ingresosTotales =
                pagoVentaRepository.sumarIngresosRealesEntreFechasPorCategoria(
                        fechaInicio, fechaFin, CategoriaProducto.IPHONE
                );

        BigDecimal gananciaTotal =
                ventaRepository.sumarGananciasEntreFechasPorCategoria(
                        fechaInicio,
                        fechaFin,
                        CategoriaProducto.IPHONE
                );

        return new DashboardIphoneDTO(
                cantidadVentas,
                cantidadVendida,
                ingresosTotales,
                gananciaTotal,
                productoRepository.sumarCapitalInvertidoEnStockPorCategoria(CategoriaProducto.IPHONE)
        );
    }

    private List<DashboardVendedorDTO> obtenerResumenIphonesPorVendedor(
            LocalDate fechaInicio,
            LocalDate fechaFin
    ) {
        List<DashboardVendedorDTO> resultados = new ArrayList<>();

        for (Vendedor vendedor : vendedorRepository.findAll()) {
            resultados.add(new DashboardVendedorDTO(
                    vendedor.getId(),
                    vendedor.getNombre(),
                    ventaRepository.contarVentasEntreFechasPorCategoriaYVendedor(
                            fechaInicio, fechaFin, CategoriaProducto.IPHONE, vendedor.getId()),
                    ventaRepository.contarProductosEntreFechasPorCategoriaYVendedor(
                            fechaInicio, fechaFin, CategoriaProducto.IPHONE, vendedor.getId()),
                    pagoVentaRepository.sumarIngresosRealesEntreFechasPorCategoriaYVendedor(
                            fechaInicio, fechaFin, CategoriaProducto.IPHONE, vendedor.getId()),
                    ventaRepository.sumarGananciasEntreFechasPorCategoriaYVendedor(
                            fechaInicio, fechaFin, CategoriaProducto.IPHONE, vendedor.getId()),
                    productoRepository.sumarCapitalInvertidoEnStockPorCategoriaYVendedor(
                            CategoriaProducto.IPHONE, vendedor.getId())
            ));
        }

        return resultados;
    }

    @Override
    public List<VentaMensualDTO> obtenerVentasPorMes(Integer anio) {

        List<VentaMensualDTO> resumenMensual = new ArrayList<>();

        for (int mes = 1; mes <= 12; mes++) {

            LocalDate fechaInicio = LocalDate.of(anio, mes, 1);

            LocalDate fechaFin = fechaInicio.withDayOfMonth(
                    fechaInicio.lengthOfMonth()
            );

            BigDecimal totalVentas = pagoVentaRepository.sumarIngresosRealesEntreFechas(
                    fechaInicio,
                    fechaFin
            );

            BigDecimal gananciaTotal = ventaRepository.sumarGananciasEntreFechas(
                    fechaInicio,
                    fechaFin
            );

            VentaMensualDTO dto = new VentaMensualDTO(
                    mes,
                    obtenerNombreMes(mes),
                    totalVentas,
                    gananciaTotal
            );

            resumenMensual.add(dto);
        }

        return resumenMensual;
    }

    @Override
    public List<VentaMensualDTO> obtenerVentasIphonePorMes(Integer anio) {
        List<VentaMensualDTO> resumenMensual = new ArrayList<>();

        for (int mes = 1; mes <= 12; mes++) {
            LocalDate fechaInicio = LocalDate.of(anio, mes, 1);
            LocalDate fechaFin = fechaInicio.withDayOfMonth(fechaInicio.lengthOfMonth());

            resumenMensual.add(new VentaMensualDTO(
                    mes,
                    obtenerNombreMes(mes),
                    pagoVentaRepository.sumarIngresosRealesEntreFechasPorCategoria(
                            fechaInicio, fechaFin, CategoriaProducto.IPHONE),
                    ventaRepository.sumarGananciasEntreFechasPorCategoria(
                            fechaInicio, fechaFin, CategoriaProducto.IPHONE)
            ));
        }

        return resumenMensual;
    }

    private String obtenerNombreMes(int mes) {

        return switch (mes) {

            case 1 -> "Enero";
            case 2 -> "Febrero";
            case 3 -> "Marzo";
            case 4 -> "Abril";
            case 5 -> "Mayo";
            case 6 -> "Junio";
            case 7 -> "Julio";
            case 8 -> "Agosto";
            case 9 -> "Septiembre";
            case 10 -> "Octubre";
            case 11 -> "Noviembre";
            case 12 -> "Diciembre";

            default -> "";
        };
    }

    @Override
    public List<ProductoVendidoDTO> obtenerTopProductosVendidos(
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

        return rankingConPedidos(fechaInicio, fechaFin, null);
    }

    @Override
    public List<ProductoVendidoDTO> obtenerTopIphonesVendidos(
            TipoPeriodo tipoPeriodo, Integer mes, Integer anio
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

        return rankingConPedidos(
                fechaInicio, fechaFin, CategoriaProducto.IPHONE
        );
    }

    private List<ProductoVendidoDTO> rankingConPedidos(LocalDate inicio, LocalDate fin, CategoriaProducto categoria) {
        List<ProductoVendidoDTO> filas = new ArrayList<>(ventaRepository.contarProductosParaRanking(inicio, fin, categoria));
        filas.addAll(ventaRepository.contarPedidosParaRanking(inicio, fin, categoria));
        java.util.Map<List<String>, ProductoVendidoDTO> agrupados = new java.util.LinkedHashMap<>();
        for (ProductoVendidoDTO fila : filas) {
            List<String> clave = java.util.Arrays.asList(
                    fila.getNombreProducto(), fila.getModelo(),
                    fila.getVarianteProducto() == null ? null : fila.getVarianteProducto().name(),
                    fila.getCapacidad(), fila.getTipoAccesorio() == null ? null : fila.getTipoAccesorio().name()
            ).stream().map(valor -> valor == null ? "" : valor.trim().toLowerCase(java.util.Locale.ROOT)).toList();
            ProductoVendidoDTO existente = agrupados.get(clave);
            if (existente == null) agrupados.put(clave, fila);
            else existente.setCantidadVendida(existente.getCantidadVendida() + fila.getCantidadVendida());
        }
        return agrupados.values().stream()
                .sorted(java.util.Comparator.comparing(ProductoVendidoDTO::getCantidadVendida).reversed()
                        .thenComparing(fila -> String.join(" ", String.valueOf(fila.getNombreProducto()),
                                String.valueOf(fila.getModelo()), String.valueOf(fila.getVarianteProducto()),
                                String.valueOf(fila.getCapacidad()))))
                .limit(10).toList();
    }
}
