package com.sitra.sitra.documento;

import com.sitra.sitra.camiones.Camion;
import com.sitra.sitra.camiones.TipoDocumento;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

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

    /**
     * Conserva un único documento por tipo para el camión: el de vencimiento
     * más lejano. Los demás registros del mismo tipo se eliminan definitivamente.
     */
    @Transactional
    public List<Documento> conservarMasRecientesPorTipo(Long camionId, Long usuarioId) {
        Map<TipoDocumento, Documento> documentoPorTipo = new EnumMap<>(TipoDocumento.class);
        List<Documento> documentosAEliminar = new ArrayList<>();

        for (Documento documento : documentoRepository.findByCamionIdAndUsuarioId(camionId, usuarioId)) {
            Documento actual = documentoPorTipo.get(documento.getTipo());
            if (actual == null) {
                documentoPorTipo.put(documento.getTipo(), documento);
            } else if (documento.getFechaVencimiento().isAfter(actual.getFechaVencimiento())) {
                documentosAEliminar.add(actual);
                documentoPorTipo.put(documento.getTipo(), documento);
            } else {
                documentosAEliminar.add(documento);
            }
        }

        if (!documentosAEliminar.isEmpty()) {
            documentoRepository.deleteAll(documentosAEliminar);
        }

        return new ArrayList<>(documentoPorTipo.values());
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

    // Registra un nuevo documento para un camión. Al reemplazar un tipo, elimina
    // todos sus registros anteriores para que el camión tenga como máximo uno por tipo.
    @Transactional
    public Documento guardarDocumento(Camion camion, Long usuarioId, Documento nuevoDocumento) {
        List<Documento> documentosAnteriores = documentoRepository
                .findByCamionIdAndUsuarioIdAndTipo(camion.getId(), usuarioId, nuevoDocumento.getTipo());
        if (!documentosAnteriores.isEmpty()) {
            documentoRepository.deleteAll(documentosAnteriores);
        }

        nuevoDocumento.setCamion(camion);
        nuevoDocumento.setUsuarioId(usuarioId);
        nuevoDocumento.setActivo(true);
        return documentoRepository.save(nuevoDocumento);
    }

    @Transactional
    public boolean registrarPago(Long documentoId, Long camionId, Long usuarioId, LocalDate fechaVencimiento) {
        return documentoRepository.findByIdAndCamionIdAndUsuarioId(documentoId, camionId, usuarioId)
                .map(documento -> {
                    documento.setFechaVencimiento(fechaVencimiento);
                    documento.setActivo(true);
                    documentoRepository.save(documento);
                    return true;
                })
                .orElse(false);
    }
}
