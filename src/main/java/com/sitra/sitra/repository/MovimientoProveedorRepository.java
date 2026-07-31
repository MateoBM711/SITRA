package com.sitra.sitra.repository;

import com.sitra.sitra.model.MovimientoProveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoProveedorRepository extends JpaRepository<MovimientoProveedor, Long> {
    List<MovimientoProveedor> findAllByUsuarioIdIsNull();
    List<MovimientoProveedor> findByProveedorCuitAndUsuarioIdOrderByFechaDescIdDesc(String proveedorCuit, Long usuarioId);

    List<MovimientoProveedor> findByProveedorCuitAndUsuarioIdOrderByFechaAscIdAsc(String proveedorCuit, Long usuarioId);

    List<MovimientoProveedor> findAllByUsuarioId(Long usuarioId);

    boolean existsByProveedorCuitAndUsuarioId(String proveedorCuit, Long usuarioId);
}
