package com.sitra.sitra.documento;

import com.sitra.sitra.camiones.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    List<Documento> findAllByUsuarioIdIsNull();
    boolean existsByCamionIdAndUsuarioId(Long camionId, Long usuarioId);
    List<Documento> findByCamionIdAndUsuarioId(Long camionId, Long usuarioId);
    List<Documento> findByCamionIdAndUsuarioIdAndActivoTrue(Long camionId, Long usuarioId);
    List<Documento> findByCamionIdAndUsuarioIdAndTipo(Long camionId, Long usuarioId, TipoDocumento tipo);
    List<Documento> findByCamionIdAndUsuarioIdAndTipoAndActivoTrue(Long camionId, Long usuarioId, TipoDocumento tipo);
    Optional<Documento> findByIdAndCamionIdAndUsuarioId(Long id, Long camionId, Long usuarioId);
    List<Documento> findByUsuarioIdAndActivoTrue(Long usuarioId);
    List<Documento> findByUsuarioIdAndFechaVencimientoBeforeAndActivoTrue(Long usuarioId, LocalDate fecha);
}
