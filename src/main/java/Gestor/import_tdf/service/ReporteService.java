package Gestor.import_tdf.service;

import Gestor.import_tdf.dto.ReporteGeneralDTO;
import Gestor.import_tdf.dto.ReporteResumenDTO;
import Gestor.import_tdf.dto.ReporteVendedorDTO;
import Gestor.import_tdf.enums.TipoPeriodo;

import java.util.List;

public interface ReporteService {
    ReporteResumenDTO obtenerResumen(TipoPeriodo tipoPeriodo);

    ReporteGeneralDTO obtenerReporteGeneral(
            TipoPeriodo tipoPeriodo,
            Integer mes,
            Integer anio
    );

    List<ReporteVendedorDTO> obtenerReportePorVendedor(
            TipoPeriodo tipoPeriodo,
            Integer mes,
            Integer anio
    );
}
