package com.sitra.sitra.viajes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ViajeRepository extends JpaRepository<ViajeController.Viaje, Long> {
    List<ViajeController.Viaje> findAllByUsuarioIdOrderByActivoDescFechaDesc(Long usuarioId);
    List<ViajeController.Viaje> findAllByUsuarioIdIsNull();

    List<ViajeController.Viaje> findAllByChoferIdAndUsuarioIdOrderByActivoDescFechaDesc(Long choferId, Long usuarioId);

    Optional<ViajeController.Viaje> findByIdAndUsuarioId(Long id, Long usuarioId);

    long countByChoferIdAndUsuarioIdAndActivoTrue(Long choferId, Long usuarioId);

    long countByChoferIdAndUsuarioIdAndActivoTrueAndFechaBetween(Long choferId, Long usuarioId, LocalDate fechaInicio, LocalDate fechaFin);
}
