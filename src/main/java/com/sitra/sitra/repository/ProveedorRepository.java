package com.sitra.sitra.repository;

import com.sitra.sitra.model.Cliente;
import com.sitra.sitra.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, String>{
    List<Proveedor> findAllByOrderByActivoDescRazonSocialAsc();
    @Query("SELECT SUM(p.saldoActual) FROM Proveedor p WHERE p.activo = true")
    Double obtenerSaldoTotal();

    boolean existsByCuit(String cuit);
    boolean existsByRazonSocialIgnoreCase(String razonSocial);

}
