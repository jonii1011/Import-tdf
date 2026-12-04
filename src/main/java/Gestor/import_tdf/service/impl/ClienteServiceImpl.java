package Gestor.import_tdf.service.impl;

import Gestor.import_tdf.entity.Cliente;
import Gestor.import_tdf.repository.ClienteRepository;
import Gestor.import_tdf.repository.VentaRepository;
import Gestor.import_tdf.dto.ClienteHistorialDTO;
import Gestor.import_tdf.entity.Venta;
import Gestor.import_tdf.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Override
    public List<Cliente> listarClientes() {
        return clienteRepository.findAll(org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.DESC, "id"));
    }

    @Override
    public Page<Cliente> listarClientesPaginados(int page, int size, String texto) {
        PageRequest pageable = PageRequest.of(page, size);
        if (texto != null && texto.trim().length() >= 2) {
            return clienteRepository.buscarClientesPaginados(texto.trim(), pageable);
        }
        return clienteRepository.findAllByOrderByIdDesc(pageable);
    }

    @Override
    public ClienteHistorialDTO obtenerHistorial(Long id) {
        buscarPorId(id);
        List<Venta> ventas = ventaRepository.findByClienteIdOrderByFechaDescIdDesc(id);
        return new ClienteHistorialDTO(
                ventaRepository.countByClienteId(id),
                ventaRepository.sumarIngresosPorCliente(id),
                ventas.isEmpty() ? null : ventas.getFirst().getFecha(),
                ventas
        );
    }

    @Override
    public List<Cliente> buscarClientes(String texto) {
        if (texto == null || texto.trim().length() < 2) {
            return List.of();
        }

        return clienteRepository.buscarClientes(texto.trim());
    }

    @Override
    public boolean existeDni(String dni) {
        String dniNormalizado = normalizarDni(dni);
        if (dniNormalizado == null) {
            return false;
        }

        return clienteRepository.existsByDniNormalizado(dniNormalizado);
    }

    @Override
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }

    @Override
    public Cliente crearCliente(Cliente cliente) {
        validarDniCliente(cliente.getDNI(), null);
        cliente.setDNI(formatearDni(cliente.getDNI()));
        return clienteRepository.save(cliente);
    }

    @Override
    public Cliente actualizarCliente(Long id, Cliente cliente) {
        Cliente c = buscarPorId(id);
        validarDniCliente(cliente.getDNI(), id);
        c.setNombre(cliente.getNombre());
        c.setApellido(cliente.getApellido());
        c.setTelefono(cliente.getTelefono());
        c.setDNI(formatearDni(cliente.getDNI()));
        return clienteRepository.save(c);
    }

    @Override
    public void eliminarCliente(Long id) {
        clienteRepository.deleteById(id);
    }

    private void validarDniCliente(String dni, Long idActual) {
        String dniNormalizado = normalizarDni(dni);

        if (dniNormalizado == null || dniNormalizado.length() < 7 || dniNormalizado.length() > 8) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe cargar un DNI válido."
            );
        }

        boolean dniYaExiste = idActual == null
                ? clienteRepository.existsByDniNormalizado(dniNormalizado)
                : clienteRepository.existsByDniNormalizadoAndIdNot(dniNormalizado, idActual);

        if (dniYaExiste) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un cliente registrado con ese DNI."
            );
        }
    }

    private String normalizarDni(String dni) {
        if (dni == null) {
            return null;
        }

        String dniNormalizado = dni.replaceAll("\\D", "");
        return dniNormalizado.isBlank() ? null : dniNormalizado;
    }

    private String formatearDni(String dni) {
        String dniNormalizado = normalizarDni(dni);

        if (dniNormalizado == null || dniNormalizado.length() <= 2) {
            return dniNormalizado;
        }

        if (dniNormalizado.length() <= 5) {
            return dniNormalizado.substring(0, 2) + "." + dniNormalizado.substring(2);
        }

        return dniNormalizado.substring(0, 2)
                + "."
                + dniNormalizado.substring(2, 5)
                + "."
                + dniNormalizado.substring(5);
    }
}
