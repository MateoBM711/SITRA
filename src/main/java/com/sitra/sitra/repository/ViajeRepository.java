package com.sitra.sitra.repository;

import com.sitra.sitra.model.Viaje;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ViajeRepository extends JpaRepository<Viaje, Long> {
    List<Viaje> findAllByUsuarioIdOrderByActivoDescFechaDesc(Long usuarioId);
    List<Viaje> findAllByUsuarioIdIsNull();

    List<Viaje> findAllByChoferIdAndUsuarioIdOrderByActivoDescFechaDesc(Long choferId, Long usuarioId);

    Optional<Viaje> findByIdAndUsuarioId(Long id, Long usuarioId);

    long countByChoferIdAndUsuarioIdAndActivoTrue(Long choferId, Long usuarioId);

    long countByChoferIdAndUsuarioIdAndActivoTrueAndFechaBetween(Long choferId, Long usuarioId, LocalDate fechaInicio, LocalDate fechaFin);
}
