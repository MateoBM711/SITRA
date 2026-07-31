package com.sitra.sitra.repository;

import com.sitra.sitra.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, String>{
    List<Proveedor> findAllByUsuarioIdOrderByActivoDescRazonSocialAsc(Long usuarioId);
    List<Proveedor> findAllByUsuarioIdIsNull();
    Optional<Proveedor> findByCuitAndUsuarioId(String cuit, Long usuarioId);
    @Query("SELECT SUM(p.saldoActual) FROM Proveedor p WHERE p.activo = true AND p.usuarioId = :usuarioId")
    Double obtenerSaldoTotal(Long usuarioId);

    boolean existsByCuitAndUsuarioId(String cuit, Long usuarioId);
    boolean existsByRazonSocialIgnoreCaseAndUsuarioId(String razonSocial, Long usuarioId);

}
