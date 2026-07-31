package com.sitra.sitra.repository;

import com.sitra.sitra.model.MovimientoCliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MovimientoClienteRepository extends JpaRepository<MovimientoCliente, Long> {
    List<MovimientoCliente> findAllByUsuarioIdIsNull();
    List<MovimientoCliente> findByClienteIdAndUsuarioIdOrderByFechaDescIdDesc(Long clienteId, Long usuarioId);

    List<MovimientoCliente> findByClienteIdAndUsuarioIdOrderByFechaAscIdAsc(Long clienteId, Long usuarioId);

    @Query("""
            SELECT m FROM MovimientoCliente m, Cliente c
            WHERE m.clienteId = c.id
              AND c.activo = true
              AND m.usuarioId = :usuarioId
            ORDER BY m.clienteId, m.fecha, m.id
            """)
    List<MovimientoCliente> findAllDeClientesActivosOrdenados(Long usuarioId);

    boolean existsByClienteIdAndUsuarioId(Long clienteId, Long usuarioId);
}
