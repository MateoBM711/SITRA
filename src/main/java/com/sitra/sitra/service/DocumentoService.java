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
    public List<Documento> listarActivosPorCamion(Long camionId) {
        return documentoRepository.findByCamionIdAndActivoTrue(camionId);
    }

    // Devuelve el documento activo de un tipo puntual para un camion (VTV, seguro, etc.)
    public Documento buscarActivoPorTipo(Long camionId, TipoDocumento tipo) {
        return documentoRepository.findByCamionIdAndTipoAndActivoTrue(camionId, tipo)
                .stream()
                .findFirst()
                .orElse(null);
    }

    // Devuelve los documentos vencidos (fechaVencimiento anterior a hoy) que siguen activos
    public List<Documento> listarVencidos() {
        return documentoRepository.findByFechaVencimientoBeforeAndActivoTrue(LocalDate.now());
    }

    // Devuelve los documentos activos que van a vencer entre hoy y la fecha limite indicada
    public List<Documento> listarProximosAVencer(LocalDate fechaLimite) {
        return documentoRepository.findByFechaVencimientoBeforeAndActivoTrue(fechaLimite);
    }

    // Registra un nuevo documento para un camion.
    // Si ya existia un documento activo del mismo tipo, lo marca como inactivo (se conserva el historial).
    public Documento guardarDocumento(Camion camion, Documento nuevoDocumento) {
        Documento actual = buscarActivoPorTipo(camion.getId(), nuevoDocumento.getTipo());

        if (actual != null) {
            actual.setActivo(false);
            documentoRepository.save(actual);
        }

        nuevoDocumento.setCamion(camion);
        nuevoDocumento.setActivo(true);
        return documentoRepository.save(nuevoDocumento);
    }
}
