package Gestor.import_tdf.repository;

import Gestor.import_tdf.entity.GastoNegocio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface GastoNegocioRepository extends JpaRepository<GastoNegocio, Long> {
    @Query("""
        SELECT COALESCE(SUM(g.montoConvertidoPesos), 0)
        FROM GastoNegocio g
        WHERE g.fecha BETWEEN :fechaInicio AND :fechaFin
        """)
    BigDecimal sumarGastosEntreFechas(LocalDate fechaInicio, LocalDate fechaFin);
}
