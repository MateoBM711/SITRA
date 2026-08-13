package com.sitra.sitra.documento;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import com.sitra.sitra.documento.Documento;
import com.sitra.sitra.camiones.TipoDocumento;
import org.junit.jupiter.api.Test;

class DocumentoVencimientoTest {

    @Test
    void vtvYPatenteAlertanHastaTreintaDiasAntesDelVencimiento() {
        assertTrue(documento(TipoDocumento.VTV, 30).isProximoAVencer());
        assertFalse(documento(TipoDocumento.VTV, 31).isProximoAVencer());
        assertTrue(documento(TipoDocumento.PATENTE, 30).isProximoAVencer());
        assertFalse(documento(TipoDocumento.PATENTE, 31).isProximoAVencer());
    }

    @Test
    void seguroAlertaHastaSieteDiasAntesDelVencimiento() {
        assertTrue(documento(TipoDocumento.SEGURO, 7).isProximoAVencer());
        assertFalse(documento(TipoDocumento.SEGURO, 8).isProximoAVencer());
    }

    @Test
    void documentoVencidoNoSeConsideraProximoAVencer() {
        Documento documento = documento(TipoDocumento.VTV, -1);

        assertTrue(documento.isVencido());
        assertFalse(documento.isProximoAVencer());
    }

    private Documento documento(TipoDocumento tipo, int diasHastaVencimiento) {
        Documento documento = new Documento();
        documento.setTipo(tipo);
        documento.setFechaVencimiento(LocalDate.now().plusDays(diasHastaVencimiento));
        return documento;
    }
}
