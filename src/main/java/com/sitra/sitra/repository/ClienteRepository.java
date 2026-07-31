package com.sitra.sitra.repository;

import com.sitra.sitra.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long>{
    List<Cliente> findAllByUsuarioIdOrderByActivoDescRazonSocialAsc(Long usuarioId);
    List<Cliente> findAllByUsuarioIdIsNull();
    Optional<Cliente> findByIdAndUsuarioId(Long id, Long usuarioId);
    @Query("SELECT SUM(c.saldoActual) FROM Cliente c WHERE c.activo = true AND c.usuarioId = :usuarioId")
    Double obtenerSaldoTotal(Long usuarioId);

    boolean existsByCuitAndUsuarioId(String cuit, Long usuarioId);
    boolean existsByRazonSocialIgnoreCaseAndUsuarioId(String razonSocial, Long usuarioId);

    // Para edición: excluye el propio registro de la búsqueda
    boolean existsByCuitAndUsuarioIdAndIdNot(String cuit, Long usuarioId, Long id);
    boolean existsByRazonSocialIgnoreCaseAndUsuarioIdAndIdNot(String razonSocial, Long usuarioId, Long id);
}
