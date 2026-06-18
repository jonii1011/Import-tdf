package Gestor.import_tdf.repository;

import Gestor.import_tdf.entity.GastoFijo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GastoFijoRepository extends JpaRepository<GastoFijo, Long> {
    List<GastoFijo> findByActivoTrue();
}
