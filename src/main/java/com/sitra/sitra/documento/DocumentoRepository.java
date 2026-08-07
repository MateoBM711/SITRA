package com.sitra.sitra.documento;

import com.sitra.sitra.camiones.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    List<Documento> findAllByUsuarioIdIsNull();
    boolean existsByCamionIdAndUsuarioId(Long camionId, Long usuarioId);
    List<Documento> findByCamionIdAndUsuarioIdAndActivoTrue(Long camionId, Long usuarioId);
    List<Documento> findByCamionIdAndUsuarioIdAndTipoAndActivoTrue(Long camionId, Long usuarioId, TipoDocumento tipo);
    List<Documento> findByUsuarioIdAndActivoTrue(Long usuarioId);
    List<Documento> findByUsuarioIdAndFechaVencimientoBeforeAndActivoTrue(Long usuarioId, LocalDate fecha);
}
