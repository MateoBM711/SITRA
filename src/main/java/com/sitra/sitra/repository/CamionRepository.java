package com.sitra.sitra.repository;

import com.sitra.sitra.model.Camion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CamionRepository extends JpaRepository<Camion, Long> {
    List<Camion> findAllByUsuarioIdOrderByActivoDescPatenteAsc(Long usuarioId);
    List<Camion> findAllByUsuarioIdIsNull();
    Optional<Camion> findByIdAndUsuarioId(Long id, Long usuarioId);
    boolean existsByPatenteAndUsuarioId(String patente, Long usuarioId);
    boolean existsByPatenteAndUsuarioIdAndIdNot(String patente, Long usuarioId, Long id);
    boolean existsByChoferIdAndUsuarioId(Long choferId, Long usuarioId);
}
