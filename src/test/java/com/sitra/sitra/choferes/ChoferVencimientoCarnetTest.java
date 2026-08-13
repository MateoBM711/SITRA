package com.sitra.sitra.choferes;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ChoferVencimientoCarnetTest {

    @Test
    void carnetProximoAVencerSoloAlertaAntesDeTreintaDias() {
        assertTrue(choferConVencimientoEn(29).isCarnetProximoAVencer());
        assertFalse(choferConVencimientoEn(30).isCarnetProximoAVencer());
    }

    @Test
    void carnetVencidoNoSeConsideraProximoAVencer() {
        Chofer chofer = choferConVencimientoEn(-1);

        assertTrue(chofer.isCarnetVencido());
        assertFalse(chofer.isCarnetProximoAVencer());
    }

    private Chofer choferConVencimientoEn(int diasHastaVencimiento) {
        Chofer chofer = new Chofer();
        chofer.setVencimientoCarnet(LocalDate.now().plusDays(diasHastaVencimiento));
        return chofer;
    }
}
