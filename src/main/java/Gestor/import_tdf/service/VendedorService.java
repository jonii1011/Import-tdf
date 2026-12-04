package Gestor.import_tdf.service;

import Gestor.import_tdf.entity.Vendedor;
import java.util.List;
import org.springframework.data.domain.Page;

public interface VendedorService {

    List<Vendedor> listarVendedores();
    Page<Vendedor> listarVendedoresPaginados(int page, int size);

    Vendedor buscarPorId(Long id);

    Vendedor crearVendedor(Vendedor vendedor);

    Vendedor actualizarVendedor(Long id, Vendedor vendedor);

    void eliminarVendedor(Long id);

}
