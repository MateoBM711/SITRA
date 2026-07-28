package com.sitra.sitra.repository;

import com.sitra.sitra.model.MovimientoProveedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoProveedorRepository extends JpaRepository<MovimientoProveedor, Long> {
    List<MovimientoProveedor> findByProveedorCuitOrderByFechaDescIdDesc(String proveedorCuit);

    List<MovimientoProveedor> findByProveedorCuitOrderByFechaAscIdAsc(String proveedorCuit);

    boolean existsByProveedorCuit(String proveedorCuit);
}
