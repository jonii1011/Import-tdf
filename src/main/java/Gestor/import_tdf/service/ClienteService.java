package Gestor.import_tdf.service;


import Gestor.import_tdf.entity.Cliente;
import Gestor.import_tdf.dto.ClienteHistorialDTO;

import java.util.List;
import org.springframework.data.domain.Page;

public interface ClienteService {

    List<Cliente> listarClientes();

    List<Cliente> buscarClientes(String texto);
    Page<Cliente> listarClientesPaginados(int page, int size, String texto);
    boolean existeDni(String dni);
    ClienteHistorialDTO obtenerHistorial(Long id);

    Cliente buscarPorId(Long id);

    Cliente crearCliente(Cliente cliente);

    Cliente actualizarCliente(Long id, Cliente cliente);
    void eliminarCliente(Long id);
}
