package com.sitra.sitra.documento;

import com.sitra.sitra.camiones.Camion;
import com.sitra.sitra.camiones.TipoDocumento;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentoServiceTest {

    @Test
    void eliminaTodosLosDocumentosAnterioresDelMismoTipoAlReemplazarlo() {
        DocumentoRepository repository = mock(DocumentoRepository.class);
        DocumentoService service = new DocumentoService(repository);
        Camion camion = new Camion();
        camion.setId(10L);
        Documento documentoAnterior = new Documento(TipoDocumento.VTV, LocalDate.of(2026, 8, 1), camion);
        Documento documentoInactivo = new Documento(TipoDocumento.VTV, LocalDate.of(2025, 8, 1), camion);
        documentoInactivo.setActivo(false);
        Documento reemplazo = new Documento(TipoDocumento.VTV, LocalDate.of(2027, 8, 1), camion);

        when(repository.findByCamionIdAndUsuarioIdAndTipo(10L, 5L, TipoDocumento.VTV))
                .thenReturn(List.of(documentoAnterior, documentoInactivo));
        when(repository.save(any(Documento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.guardarDocumento(camion, 5L, reemplazo);

        verify(repository).deleteAll(List.of(documentoAnterior, documentoInactivo));
        verify(repository).save(reemplazo);
    }

    @Test
    void conservaSoloElDocumentoConVencimientoMasLejanoDeCadaTipo() {
        DocumentoRepository repository = mock(DocumentoRepository.class);
        DocumentoService service = new DocumentoService(repository);
        Camion camion = new Camion();
        camion.setId(10L);
        Documento vtvVencido = new Documento(TipoDocumento.VTV, LocalDate.of(2026, 8, 1), camion);
        Documento vtvVigente = new Documento(TipoDocumento.VTV, LocalDate.of(2027, 8, 1), camion);
        Documento seguro = new Documento(TipoDocumento.SEGURO, LocalDate.of(2027, 1, 1), camion);

        when(repository.findByCamionIdAndUsuarioId(10L, 5L))
                .thenReturn(List.of(vtvVencido, vtvVigente, seguro));

        List<Documento> documentos = service.conservarMasRecientesPorTipo(10L, 5L);

        assertEquals(List.of(vtvVigente, seguro), documentos);
        verify(repository).deleteAll(List.of(vtvVencido));
    }

    @Test
    void registraElPagoActualizandoElVencimientoDelDocumentoDelCamion() {
        DocumentoRepository repository = mock(DocumentoRepository.class);
        DocumentoService service = new DocumentoService(repository);
        Camion camion = new Camion();
        camion.setId(10L);
        Documento documento = new Documento(TipoDocumento.SEGURO, LocalDate.of(2026, 8, 1), camion);
        documento.setActivo(false);

        when(repository.findByIdAndCamionIdAndUsuarioId(15L, 10L, 5L)).thenReturn(Optional.of(documento));

        boolean actualizado = service.registrarPago(15L, 10L, 5L, LocalDate.of(2027, 8, 1));

        assertTrue(actualizado);
        assertEquals(LocalDate.of(2027, 8, 1), documento.getFechaVencimiento());
        assertTrue(documento.isActivo());
        verify(repository).save(documento);
    }
}
