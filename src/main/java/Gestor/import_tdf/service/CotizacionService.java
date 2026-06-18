package Gestor.import_tdf.service;

import Gestor.import_tdf.entity.Cotizacion;

public interface CotizacionService {

    Cotizacion obtenerCotizacionActual();
    Cotizacion actualizarCotizacionDesdeApi();

}
