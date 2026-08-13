package com.sitra.sitra.cheques;

import com.sitra.sitra.usuarios.AuthService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeControllerTest {

    @Mock
    private ChequeRepository chequeRepository;

    @Mock
    private ChequeService chequeService;

    @Mock
    private HttpSession session;

    @Test
    void guardaChequesNuevosPropiosYTercerosComoDisponibles() {
        ChequeController controller = new ChequeController(chequeRepository, chequeService);
        when(session.getAttribute("usuario"))
                .thenReturn(new AuthService.UsuarioAutenticado(1L, "usuario@sitra.com", "Usuario", "USUARIO"));

        String vista = guardarChequeNuevo(controller, TipoCheque.PROPIO);
        guardarChequeNuevo(controller, TipoCheque.TERCERO);

        ArgumentCaptor<Cheque> chequeGuardado = ArgumentCaptor.forClass(Cheque.class);
        verify(chequeRepository, org.mockito.Mockito.times(2)).save(chequeGuardado.capture());
        assertEquals("redirect:/cheques", vista);
        chequeGuardado.getAllValues().forEach(cheque ->
                assertEquals(TipoEstado.DISPONIBLE, cheque.getEstado()));
    }

    @Test
    void listaChequesEnElOrdenDefinidoPorEstado() {
        ChequeController controller = new ChequeController(chequeRepository, chequeService);
        when(session.getAttribute("usuario"))
                .thenReturn(new AuthService.UsuarioAutenticado(1L, "usuario@sitra.com", "Usuario", "USUARIO"));
        Cheque vencido = cheque(TipoEstado.VENCIDO);
        Cheque anulado = cheque(TipoEstado.ANULADO);
        Cheque cobrado = cheque(TipoEstado.COBRADO, new BigDecimal("20"));
        Cheque depositado = cheque(TipoEstado.DEPOSITADO);
        Cheque endosado = cheque(TipoEstado.ENDOSADO);
        Cheque entregado = cheque(TipoEstado.ENTREGADO);
        Cheque disponible = cheque(TipoEstado.DISPONIBLE, new BigDecimal("30"));
        when(chequeRepository.findByUsuarioId(anyLong()))
                .thenReturn(List.of(vencido, anulado, cobrado, depositado, endosado, entregado, disponible));

        ExtendedModelMap model = new ExtendedModelMap();
        String vista = controller.listarCheques(model, session);

        assertEquals("cheques/listaCheques", vista);
        assertEquals(List.of(disponible, cobrado, depositado, endosado, entregado, anulado, vencido),
                model.getAttribute("cheques"));
        assertEquals(new BigDecimal("30"), model.getAttribute("saldoTotalCheques"));
    }

    private Cheque cheque(TipoEstado estado) {
        return cheque(estado, BigDecimal.TEN);
    }

    private Cheque cheque(TipoEstado estado, BigDecimal importe) {
        Cheque cheque = new Cheque();
        cheque.setEstado(estado);
        cheque.setImporte(importe);
        return cheque;
    }

    private String guardarChequeNuevo(ChequeController controller, TipoCheque tipoCheque) {
        Cheque cheque = new Cheque("00000001", tipoCheque, "Banco", LocalDate.now(),
                LocalDate.now().plusDays(1), BigDecimal.TEN, TipoEstado.ANULADO, "Librador", "Beneficiario");
        return controller.guardarCheque(cheque, new BeanPropertyBindingResult(cheque, "cheque"),
                new ExtendedModelMap(), session);
    }
}
