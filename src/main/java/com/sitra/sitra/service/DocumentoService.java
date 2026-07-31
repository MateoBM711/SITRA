package com.sitra.sitra.service;

import com.sitra.sitra.model.Camion;
import com.sitra.sitra.model.Documento;
import com.sitra.sitra.model.TipoDocumento;
import com.sitra.sitra.repository.DocumentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DocumentoService {

    private final DocumentoRepository documentoRepository;

    @Autowired
    public DocumentoService(DocumentoRepository documentoRepository) {
        this.documentoRepository = documentoRepository;
    }

    // Devuelve los documentos activos de un camion
    public List<Documento> listarActivosPorCamion(Long camionId, Long usuarioId) {
        return documentoRepository.findByCamionIdAndUsuarioIdAndActivoTrue(camionId, usuarioId);
    }

    // Devuelve el documento activo de un tipo puntual para un camion (VTV, seguro, etc.)
    public Documento buscarActivoPorTipo(Long camionId, Long usuarioId, TipoDocumento tipo) {
        return documentoRepository.findByCamionIdAndUsuarioIdAndTipoAndActivoTrue(camionId, usuarioId, tipo)
                .stream()
                .findFirst()
                .orElse(null);
    }

    // Devuelve los documentos vencidos (fechaVencimiento anterior a hoy) que siguen activos
    public List<Documento> listarVencidos(Long usuarioId) {
        return documentoRepository.findByUsuarioIdAndFechaVencimientoBeforeAndActivoTrue(usuarioId, LocalDate.now());
    }

    // Devuelve los documentos activos que van a vencer entre hoy y la fecha limite indicada
    public List<Documento> listarProximosAVencer(Long usuarioId, LocalDate fechaLimite) {
        return documentoRepository.findByUsuarioIdAndFechaVencimientoBeforeAndActivoTrue(usuarioId, fechaLimite);
    }

    // Registra un nuevo documento para un camion.
    // Si ya existia un documento activo del mismo tipo, lo marca como inactivo (se conserva el historial).
    public Documento guardarDocumento(Camion camion, Long usuarioId, Documento nuevoDocumento) {
        Documento actual = buscarActivoPorTipo(camion.getId(), usuarioId, nuevoDocumento.getTipo());

        if (actual != null) {
            actual.setActivo(false);
            documentoRepository.save(actual);
        }

        nuevoDocumento.setCamion(camion);
        nuevoDocumento.setUsuarioId(usuarioId);
        nuevoDocumento.setActivo(true);
        return documentoRepository.save(nuevoDocumento);
    }
}
