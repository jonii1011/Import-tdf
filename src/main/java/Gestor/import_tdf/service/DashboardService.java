package Gestor.import_tdf.service;

import Gestor.import_tdf.dto.DashboardGeneralDTO;
import Gestor.import_tdf.dto.ProductoVendidoDTO;
import Gestor.import_tdf.dto.VentaMensualDTO;
import Gestor.import_tdf.enums.TipoPeriodo;

import java.util.List;

public interface DashboardService {
    DashboardGeneralDTO obtenerResumenDelDia(TipoPeriodo tipoPeriodo);
    DashboardGeneralDTO obtenerResumenMensual(Integer mes, Integer anio);
    List<VentaMensualDTO> obtenerVentasPorMes(Integer anio);
    List<VentaMensualDTO> obtenerVentasIphonePorMes(Integer anio);
    List<ProductoVendidoDTO> obtenerTopProductosVendidos(
            TipoPeriodo tipoPeriodo,
            Integer mes,
            Integer anio
    );
    List<ProductoVendidoDTO> obtenerTopIphonesVendidos(
            TipoPeriodo tipoPeriodo, Integer mes, Integer anio
    );
}
