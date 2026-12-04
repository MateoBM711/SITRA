package com.sitra.sitra.proveedor;

import com.sitra.sitra.cheques.ChequeRepository;
import com.sitra.sitra.usuarios.AuthService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProveedorControllerTest {

    @Mock
    private ProveedorRepository proveedorRepository;
    @Mock
    private ProveedorService proveedorService;
    @Mock
    private MovimientoProveedorRepository movimientoRepository;
    @Mock
    private ChequeRepository chequeRepository;
    @Mock
    private HttpSession session;

    @Test
    void conservaLosMovimientosAlCambiarElCuitDelProveedor() {
        String cuitAnterior = "20-12345678-9";
        String cuitNuevo = "27-98765432-1";
        Proveedor anterior = new Proveedor();
        anterior.setCuit(cuitAnterior);
        anterior.setSaldoActual(new BigDecimal("150"));
        MovimientoProveedor movimiento = new MovimientoProveedor(cuitAnterior, "factura-compra",
                new BigDecimal("150"), "A-1", new BigDecimal("-150"));
        Proveedor actualizado = new Proveedor();
        actualizado.setCuit(cuitNuevo);
        actualizado.setRazonSocial("Proveedor actualizado");
        ProveedorController controller = new ProveedorController(proveedorRepository, proveedorService,
                movimientoRepository, chequeRepository);

        when(session.getAttribute("usuario"))
                .thenReturn(new AuthService.UsuarioAutenticado(1L, "usuario@sitra.com", "Usuario", "USUARIO"));
        when(proveedorRepository.findByCuitAndUsuarioId(cuitAnterior, 1L)).thenReturn(Optional.of(anterior));
        when(movimientoRepository.findByProveedorCuitAndUsuarioIdOrderByFechaAscIdAsc(cuitAnterior, 1L))
                .thenReturn(List.of(movimiento));

        String vista = controller.guardarProveedor(actualizado, cuitAnterior, session);

        verify(movimientoRepository).saveAll(List.of(movimiento));
        assertEquals(cuitNuevo, movimiento.getProveedorCuit());
        assertEquals(new BigDecimal("150"), actualizado.getSaldoActual());
        assertEquals("redirect:/proveedores", vista);
    }
}
