package com.sitra.sitra.cheques;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ChequeServiceTest {

    @Mock
    private ChequeRepository chequeRepository;

    @InjectMocks
    private ChequeService chequeService;

    @Test
    void venceChequeDisponibleConFechaAnteriorAHoy() {
        Cheque cheque = new Cheque();
        cheque.setEstado(TipoEstado.DISPONIBLE);
        cheque.setFechaVencimiento(LocalDate.now().minusDays(1));

        chequeService.actualizarEstadoPorVencimiento(cheque);

        assertEquals(TipoEstado.VENCIDO, cheque.getEstado());
    }

    @Test
    void mantieneDisponibleElChequeQueVenceHoy() {
        Cheque cheque = new Cheque();
        cheque.setEstado(TipoEstado.DISPONIBLE);
        cheque.setFechaVencimiento(LocalDate.now());

        chequeService.actualizarEstadoPorVencimiento(cheque);

        assertEquals(TipoEstado.DISPONIBLE, cheque.getEstado());
    }

    @Test
    void actualizaEnBloqueSoloLosChequesDisponiblesVencidos() {
        chequeService.actualizarEstadosVencidos();

        verify(chequeRepository).actualizarDisponiblesVencidos(
                TipoEstado.DISPONIBLE, TipoEstado.VENCIDO, LocalDate.now());
    }
}
