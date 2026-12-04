package Gestor.import_tdf.controller;

import Gestor.import_tdf.entity.CompraProveedor;
import Gestor.import_tdf.enums.EstadoCompraProveedor;
import Gestor.import_tdf.service.CompraProveedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/compras-proveedores")
public class CompraProveedorController {

    @Autowired
    private CompraProveedorService compraProveedorService;

    @GetMapping
    public List<CompraProveedor> listarCompras() {
        return compraProveedorService.listarCompras();
    }

    @GetMapping("/{id}")
    public CompraProveedor buscarPorId(@PathVariable Long id) {
        return compraProveedorService.buscarPorId(id);
    }

    @PostMapping
    public CompraProveedor crearCompra(@RequestBody CompraProveedor compraProveedor) {
        return compraProveedorService.crearCompra(compraProveedor);
    }

    @PutMapping("/{id}")
    public CompraProveedor actualizarCompra(
            @PathVariable Long id,
            @RequestBody CompraProveedor compraActualizada
    ) {
        return compraProveedorService.actualizarCompra(id, compraActualizada);
    }

    @PatchMapping("/{id}/estado")
    public CompraProveedor cambiarEstado(
            @PathVariable Long id,
            @RequestParam EstadoCompraProveedor estado
    ) {
        return compraProveedorService.cambiarEstado(id, estado);
    }

    @PatchMapping("/{id}/importes")
    public CompraProveedor actualizarImportes(
            @PathVariable Long id,
            @RequestBody CompraProveedor compraActualizada
    ) {
        return compraProveedorService.actualizarImportes(id, compraActualizada);
    }

    @PostMapping("/{id}/recibir")
    public CompraProveedor recibirCompra(@PathVariable Long id) {
        return compraProveedorService.recibirCompra(id);
    }

    @PostMapping("/{id}/deshacer-recepcion")
    public CompraProveedor deshacerRecepcion(@PathVariable Long id) {
        return compraProveedorService.deshacerRecepcion(id);
    }

    @PostMapping("/{id}/pedidos/{detalleId}/registrar-ganancia")
    public CompraProveedor registrarGananciaPedido(
            @PathVariable Long id,
            @PathVariable Long detalleId
    ) {
        return compraProveedorService.registrarGananciaPedido(id, detalleId);
    }

    @PostMapping("/{id}/resolver-diferencia")
    public CompraProveedor resolverDiferencia(@PathVariable Long id) {
        return compraProveedorService.resolverDiferencia(id);
    }

    @DeleteMapping("/{id}")
    public void eliminarCompra(@PathVariable Long id) {
        compraProveedorService.eliminarCompra(id);
    }
}
