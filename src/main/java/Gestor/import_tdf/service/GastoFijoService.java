package Gestor.import_tdf.service;

import Gestor.import_tdf.entity.GastoFijo;
import Gestor.import_tdf.entity.GastoNegocio;

import java.util.List;

public interface GastoFijoService {

    List<GastoFijo> listarGastosFijos();

    GastoFijo guardarGastoFijo(GastoFijo gastoFijo);

    List<GastoNegocio> generarGastosFijosDelMes(Integer mes, Integer anio);

    void eliminarGastoFijo(Long id);
}
