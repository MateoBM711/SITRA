package com.sitra.sitra.repository;

import com.sitra.sitra.model.Camion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CamionRepository extends JpaRepository<Camion, Long> {
    List<Camion> findAllByOrderByActivoDescPatenteAsc();
    boolean existsByPatente(String patente);
    boolean existsByPatenteAndIdNot(String patente, Long id);
    boolean existsByChoferId(Long choferId);
}
