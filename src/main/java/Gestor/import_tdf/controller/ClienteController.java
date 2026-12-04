package Gestor.import_tdf.controller;

import Gestor.import_tdf.entity.Cliente;
import Gestor.import_tdf.dto.ClienteHistorialDTO;
import Gestor.import_tdf.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    // LISTAR TODOS
    @GetMapping
    public List<Cliente> listarClientes() {
        return clienteService.listarClientes();
    }

    @GetMapping("/paginados")
    public Page<Cliente> listarClientesPaginados(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String texto
    ) {
        return clienteService.listarClientesPaginados(page, size, texto);
    }

    @GetMapping("/buscar")
    public List<Cliente> buscarClientes(@RequestParam String texto) {
        return clienteService.buscarClientes(texto);
    }

    @GetMapping("/existe-dni")
    public boolean existeDni(@RequestParam String dni) {
        return clienteService.existeDni(dni);
    }

    // BUSCAR POR ID
    @GetMapping("/{id}")
    public Cliente buscarPorId(@PathVariable Long id) {
        return clienteService.buscarPorId(id);
    }

    @GetMapping("/{id}/historial")
    public ClienteHistorialDTO obtenerHistorial(@PathVariable Long id) {
        return clienteService.obtenerHistorial(id);
    }

    // CREAR
    @PostMapping
    public Cliente crearVendedor(@RequestBody Cliente cliente) {
        return clienteService.crearCliente(cliente);
    }

    // ACTUALIZAR
    @PutMapping("/{id}")
    public Cliente actualizarVendedor(@PathVariable Long id, @RequestBody Cliente cliente) {
        return clienteService.actualizarCliente(id, cliente);
    }

    // ELIMINAR
    @DeleteMapping("/{id}")
    public void eliminarVendedor(@PathVariable Long id) {
        clienteService.eliminarCliente(id);
    }
}
