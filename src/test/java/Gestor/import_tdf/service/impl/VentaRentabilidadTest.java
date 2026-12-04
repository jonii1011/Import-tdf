package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.entity.Venta;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class VentaRentabilidadTest {
    @Test
    void calculaGananciaSobreCostoYAdmitePerdidas() {
        Venta venta = new Venta();
        venta.setTotalVentaPesos(new BigDecimal("1300000"));
        venta.setGananciaTotalPesos(new BigDecimal("300000"));
        assertThat(venta.getRentabilidadPorcentaje()).isEqualByComparingTo("30");
        venta.setTotalVentaPesos(new BigDecimal("900000"));
        venta.setGananciaTotalPesos(new BigDecimal("-100000"));
        assertThat(venta.getRentabilidadPorcentaje()).isEqualByComparingTo("-10");
    }

    @Test
    void noInventaPorcentajeSinCostoOEnPedidos() {
        Venta venta = new Venta();
        venta.setTotalVentaPesos(new BigDecimal("100"));
        venta.setGananciaTotalPesos(new BigDecimal("100"));
        assertThat(venta.getRentabilidadPorcentaje()).isNull();
        venta.setVentaAPedido(true);
        venta.setTotalVentaPesos(BigDecimal.ZERO);
        assertThat(venta.getRentabilidadPorcentaje()).isNull();
    }
}
