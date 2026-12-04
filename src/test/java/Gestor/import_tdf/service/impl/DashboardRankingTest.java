package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.dto.ProductoVendidoDTO;
import Gestor.import_tdf.enums.TipoPeriodo;
import Gestor.import_tdf.enums.VarianteProducto;
import Gestor.import_tdf.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.LocalDate;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class DashboardRankingTest {
    @Test
    void sumaVentaNormalYPedidoDelMismoModelo() {
        VentaRepository ventas = mock(VentaRepository.class);
        DashboardServiceImpl service = new DashboardServiceImpl();
        ReflectionTestUtils.setField(service, "ventaRepository", ventas);
        LocalDate inicio = LocalDate.of(2026, 10, 1);
        LocalDate fin = LocalDate.of(2026, 10, 31);
        when(ventas.contarProductosParaRanking(inicio, fin, null)).thenReturn(List.of(
                new ProductoVendidoDTO(1L, "iPhone", "18", VarianteProducto.PRO, "256GB", null, 1L)));
        when(ventas.contarPedidosParaRanking(inicio, fin, null)).thenReturn(List.of(
                new ProductoVendidoDTO(2L, "iPhone", "18", VarianteProducto.PRO, "256GB", null, 1L)));
        var ranking = service.obtenerTopProductosVendidos(TipoPeriodo.MES, 10, 2026);
        assertThat(ranking).hasSize(1);
        assertThat(ranking.getFirst().getCantidadVendida()).isEqualTo(2L);
    }
}
