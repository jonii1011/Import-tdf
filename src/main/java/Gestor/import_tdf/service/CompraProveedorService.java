package Gestor.import_tdf.service;

import Gestor.import_tdf.entity.CompraProveedor;
import Gestor.import_tdf.enums.EstadoCompraProveedor;

import java.util.List;

public interface CompraProveedorService {

    List<CompraProveedor> listarCompras();

    CompraProveedor buscarPorId(Long id);

    CompraProveedor crearCompra(CompraProveedor compraProveedor);

    CompraProveedor actualizarCompra(Long id, CompraProveedor compraActualizada);

    CompraProveedor cambiarEstado(Long id, EstadoCompraProveedor estado);

    CompraProveedor actualizarImportes(Long id, CompraProveedor compraActualizada);

    CompraProveedor recibirCompra(Long id);

    CompraProveedor deshacerRecepcion(Long id);

    CompraProveedor registrarGananciaPedido(Long compraId, Long detalleId);

    CompraProveedor resolverDiferencia(Long id);

    void eliminarCompra(Long id);
}
