package com.sitra.sitra.proveedor;

import com.sitra.sitra.cheques.ChequeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProveedorServiceTest {

    private static final long USUARIO_ID = 1L;
    private static final String CUIT = "20-12345678-9";

    @Mock
    private ProveedorRepository proveedorRepository;
    @Mock
    private MovimientoProveedorRepository movimientoRepository;
    @Mock
    private ChequeRepository chequeRepository;

    @Test
    void recalculaElSaldoAlEditarUnMovimiento() {
        Proveedor proveedor = new Proveedor();
        proveedor.setSaldoActual(new BigDecimal("-150"));
        MovimientoProveedor facturaInicial = movimiento("factura-compra", "100");
        MovimientoProveedor pago = movimiento("pago-parcial", "50");
        MovimientoProveedor facturaEditada = movimiento("factura-compra", "100");
        ProveedorService service = new ProveedorService(proveedorRepository, movimientoRepository, chequeRepository);

        when(proveedorRepository.findByCuitAndUsuarioId(CUIT, USUARIO_ID)).thenReturn(Optional.of(proveedor));
        when(movimientoRepository.findById(30L)).thenReturn(Optional.of(facturaEditada));
        when(movimientoRepository.findByProveedorCuitAndUsuarioIdOrderByFechaAscIdAsc(CUIT, USUARIO_ID))
                .thenReturn(List.of(facturaInicial, pago, facturaEditada));

        service.editarMovimiento(CUIT, USUARIO_ID, 30L, "factura-compra", new BigDecimal("200"),
                "A", "0001", null, null, null);

        assertEquals(new BigDecimal("-250"), proveedor.getSaldoActual());
        assertEquals(new BigDecimal("-100"), facturaInicial.getSaldoPosterior());
        assertEquals(new BigDecimal("-50"), pago.getSaldoPosterior());
        assertEquals(new BigDecimal("-250"), facturaEditada.getSaldoPosterior());
    }

    private MovimientoProveedor movimiento(String tipo, String monto) {
        MovimientoProveedor movimiento = new MovimientoProveedor(CUIT, tipo, new BigDecimal(monto), "CMP", BigDecimal.ZERO);
        movimiento.setUsuarioId(USUARIO_ID);
        return movimiento;
    }
}
