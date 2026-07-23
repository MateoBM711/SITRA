package com.sitra.sitra.repository;

import com.sitra.sitra.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long>{
    List<Cliente> findAllByOrderByActivoDescRazonSocialAsc();
    @Query("SELECT SUM(c.saldoActual) FROM Cliente c WHERE c.activo = true")
    Double obtenerSaldoTotal();

    boolean existsByCuit(String cuit);
    boolean existsByRazonSocialIgnoreCase(String razonSocial);

    // Para edición: excluye el propio registro de la búsqueda
    boolean existsByCuitAndIdNot(String cuit, Long id);
    boolean existsByRazonSocialIgnoreCaseAndIdNot(String razonSocial, Long id);
}

