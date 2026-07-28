package com.sitra.sitra.repository;

import com.sitra.sitra.model.Documento;
import com.sitra.sitra.model.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    boolean existsByCamionId(Long camionId);
    List<Documento> findByCamionIdAndActivoTrue(Long camionId);
    List<Documento> findByCamionIdAndTipoAndActivoTrue(Long camionId, TipoDocumento tipo);
    List<Documento> findByFechaVencimientoBeforeAndActivoTrue(LocalDate fecha);
}
