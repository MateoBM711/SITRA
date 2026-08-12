package com.sitra.sitra.camiones;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CamionRepository extends JpaRepository<Camion, Long> {
    List<Camion> findAllByUsuarioIdOrderByActivoDescPatenteAsc(Long usuarioId);
    List<Camion> findAllByUsuarioIdIsNull();
    Optional<Camion> findByIdAndUsuarioId(Long id, Long usuarioId);
    Optional<Camion> findByIdAndUsuarioIdAndChoferId(Long id, Long usuarioId, Long choferId);
    boolean existsByPatenteAndUsuarioId(String patente, Long usuarioId);
    boolean existsByPatenteAndUsuarioIdAndIdNot(String patente, Long usuarioId, Long id);
    boolean existsByChoferIdAndUsuarioId(Long choferId, Long usuarioId);
}
