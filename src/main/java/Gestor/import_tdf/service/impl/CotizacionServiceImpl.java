package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.dto.DolarApiResponse;
import Gestor.import_tdf.entity.Cotizacion;
import Gestor.import_tdf.repository.CotizacionRepository;
import Gestor.import_tdf.service.CotizacionService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;

@Service
public class CotizacionServiceImpl implements CotizacionService {

    private final CotizacionRepository cotizacionRepository;

    public CotizacionServiceImpl(CotizacionRepository cotizacionRepository) {
        this.cotizacionRepository = cotizacionRepository;
    }

    @Override
    public Cotizacion obtenerCotizacionActual() {

        return cotizacionRepository.findTopByOrderByFechaDescIdDesc()
                .filter(cotizacion -> cotizacion.getFecha().equals(LocalDate.now()))
                .orElseGet(this::actualizarCotizacionDesdeApi);

    }

    @Override
    public Cotizacion actualizarCotizacionDesdeApi() {

        RestTemplate restTemplate = new RestTemplate();

        DolarApiResponse response = restTemplate.getForObject(
                "https://dolarapi.com/v1/dolares/cripto",
                DolarApiResponse.class
        );

        Cotizacion cotizacion = new Cotizacion();
        cotizacion.setFecha(LocalDate.now());
        cotizacion.setValorUsdt(response.getVenta());

        return cotizacionRepository.save(cotizacion);
    }
}
