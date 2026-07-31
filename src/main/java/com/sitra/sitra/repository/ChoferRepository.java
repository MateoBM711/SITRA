package com.sitra.sitra.repository;

import com.sitra.sitra.model.Chofer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChoferRepository extends JpaRepository<Chofer, Long> {
    List<Chofer> findAllByUsuarioIdOrderByActivoDescNombreAsc(Long usuarioId);
    List<Chofer> findAllByUsuarioIdIsNull();
    Optional<Chofer> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByDniAndUsuarioId(String dni, Long usuarioId);
    boolean existsByDniAndUsuarioIdAndIdNot(String dni, Long usuarioId, Long id);
    boolean existsByNombreIgnoreCaseAndUsuarioId(String nombre, Long usuarioId);

}
