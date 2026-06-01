package Gestor.import_tdf.service;

import Gestor.import_tdf.dto.ReporteResumenDTO;
import Gestor.import_tdf.enums.TipoPeriodo;

public interface ReporteService {
    ReporteResumenDTO obtenerResumen(TipoPeriodo tipoPeriodo);
}
