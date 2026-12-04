package Gestor.import_tdf.repository;

import Gestor.import_tdf.entity.CompraProveedor;
import Gestor.import_tdf.enums.EstadoCompraProveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompraProveedorRepository extends JpaRepository<CompraProveedor, Long> {

    List<CompraProveedor> findAllByOrderByFechaCompraDescIdDesc();

    List<CompraProveedor> findByEstadoOrderByFechaCompraDescIdDesc(EstadoCompraProveedor estado);
}
