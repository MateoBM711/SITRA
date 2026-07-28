package com.sitra.sitra.repository;

import com.sitra.sitra.model.MovimientoCliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoClienteRepository extends JpaRepository<MovimientoCliente, Long> {
    List<MovimientoCliente> findByClienteIdOrderByFechaDescIdDesc(Long clienteId);

    List<MovimientoCliente> findByClienteIdOrderByFechaAscIdAsc(Long clienteId);

    boolean existsByClienteId(Long clienteId);
}
