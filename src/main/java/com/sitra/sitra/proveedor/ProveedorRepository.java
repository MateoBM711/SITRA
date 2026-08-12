package com.sitra.sitra.proveedor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, String>{
    @Query("""
            SELECT p
            FROM Proveedor p
            WHERE p.usuarioId = :usuarioId
            ORDER BY
                CASE WHEN p.saldoActual < -p.saldoLimite THEN 0 ELSE 1 END,
                p.activo DESC,
                p.razonSocial ASC
            """)
    List<Proveedor> findAllByUsuarioIdOrderByActivoDescRazonSocialAsc(Long usuarioId);
    List<Proveedor> findAllByUsuarioIdIsNull();
    Optional<Proveedor> findByCuitAndUsuarioId(String cuit, Long usuarioId);
    @Query("SELECT SUM(p.saldoActual) FROM Proveedor p WHERE p.activo = true AND p.usuarioId = :usuarioId")
    Double obtenerSaldoTotal(Long usuarioId);

    boolean existsByCuitAndUsuarioId(String cuit, Long usuarioId);
    boolean existsByRazonSocialIgnoreCaseAndUsuarioId(String razonSocial, Long usuarioId);

}
