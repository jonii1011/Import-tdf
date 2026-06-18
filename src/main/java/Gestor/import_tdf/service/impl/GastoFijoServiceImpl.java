package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.entity.GastoFijo;
import Gestor.import_tdf.entity.GastoNegocio;
import Gestor.import_tdf.repository.GastoFijoRepository;
import Gestor.import_tdf.repository.GastoNegocioRepository;
import Gestor.import_tdf.service.GastoFijoService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class GastoFijoServiceImpl implements GastoFijoService {

    private final GastoFijoRepository gastoFijoRepository;
    private final GastoNegocioRepository gastoNegocioRepository;

    public GastoFijoServiceImpl(
            GastoFijoRepository gastoFijoRepository,
            GastoNegocioRepository gastoNegocioRepository
    ) {
        this.gastoFijoRepository = gastoFijoRepository;
        this.gastoNegocioRepository = gastoNegocioRepository;
    }

    @Override
    public List<GastoFijo> listarGastosFijos() {
        return gastoFijoRepository.findAll();
    }

    @Override
    public GastoFijo guardarGastoFijo(GastoFijo gastoFijo) {
        gastoFijo.setActivo(true);
        return gastoFijoRepository.save(gastoFijo);
    }

    @Override
    public List<GastoNegocio> generarGastosFijosDelMes(Integer mes, Integer anio) {

        List<GastoFijo> gastosFijos = gastoFijoRepository.findByActivoTrue();

        List<GastoNegocio> gastosGenerados = new ArrayList<>();

        for (GastoFijo gastoFijo : gastosFijos) {

            GastoNegocio gasto = new GastoNegocio();

            gasto.setFecha(LocalDate.of(anio, mes, gastoFijo.getDiaPago()));
            gasto.setDescripcion(gastoFijo.getDescripcion());
            gasto.setCategoriaGasto(gastoFijo.getCategoriaGasto());
            gasto.setMonto(gastoFijo.getMonto());
            gasto.setMesCorrespondiente(mes);
            gasto.setAnioCorrespondiente(anio);
            gasto.setVendedor(gastoFijo.getVendedor());

            gastosGenerados.add(gastoNegocioRepository.save(gasto));
        }

        return gastosGenerados;
    }

    @Override
    public void eliminarGastoFijo(Long id) {
        gastoFijoRepository.deleteById(id);
    }
}
