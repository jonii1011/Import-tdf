package Gestor.import_tdf.repository;

import Gestor.import_tdf.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    @Query("""
    SELECT c
    FROM Cliente c
    WHERE
        LOWER(c.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(c.Apellido) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(c.DNI) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(c.telefono) LIKE LOWER(CONCAT('%', :texto, '%'))
    ORDER BY c.nombre, c.Apellido
""")
    List<Cliente> buscarClientes(String texto);

    Page<Cliente> findAllByOrderByIdDesc(Pageable pageable);

    @Query("""
        SELECT COUNT(c) > 0 FROM Cliente c
        WHERE FUNCTION(
            'REPLACE',
            FUNCTION(
                'REPLACE',
                FUNCTION('REPLACE', c.DNI, '.', ''),
                '-',
                ''
            ),
            ' ',
            ''
        ) = :dni
        """)
    boolean existsByDniNormalizado(String dni);

    @Query("""
        SELECT COUNT(c) > 0 FROM Cliente c
        WHERE c.id <> :id
        AND FUNCTION(
            'REPLACE',
            FUNCTION(
                'REPLACE',
                FUNCTION('REPLACE', c.DNI, '.', ''),
                '-',
                ''
            ),
            ' ',
            ''
        ) = :dni
        """)
    boolean existsByDniNormalizadoAndIdNot(String dni, Long id);

    @Query("""
        SELECT c FROM Cliente c
        WHERE LOWER(c.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(c.Apellido) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(c.DNI) LIKE LOWER(CONCAT('%', :texto, '%'))
        OR LOWER(c.telefono) LIKE LOWER(CONCAT('%', :texto, '%'))
        ORDER BY c.id DESC
        """)
    Page<Cliente> buscarClientesPaginados(String texto, Pageable pageable);
}
