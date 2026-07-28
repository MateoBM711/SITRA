package com.sitra.sitra.repository;

import com.sitra.sitra.model.Viaje;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ViajeRepository extends JpaRepository<Viaje, Long> {
    List<Viaje> findAllByOrderByFechaDesc();
}
