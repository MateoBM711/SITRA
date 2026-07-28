package com.sitra.sitra.repository;

import com.sitra.sitra.model.Chofer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChoferRepository extends JpaRepository<Chofer, Long> {
    List<Chofer> findAllByOrderByActivoDescNombreAsc();

    boolean existsByDni(String dni);
    boolean existsByDniAndIdNot(String dni, Long id);
    boolean existsByNombreIgnoreCase(String nombre);

}
