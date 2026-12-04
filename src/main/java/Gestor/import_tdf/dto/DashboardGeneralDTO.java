package Gestor.import_tdf.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DashboardGeneralDTO {

    private DashboardResumenDTO totalNegocio;

    private DashboardIphoneDTO totalIphones;

    private List<DashboardVendedorDTO> totalesPorVendedor;

    private List<DashboardVendedorDTO> totalesIphonePorVendedor;
}
