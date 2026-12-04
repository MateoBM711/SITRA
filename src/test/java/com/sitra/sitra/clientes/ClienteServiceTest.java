package com.sitra.sitra.clientes;

import com.sitra.sitra.cheques.Cheque;
import com.sitra.sitra.cheques.ChequeRepository;
import com.sitra.sitra.cheques.TipoCheque;
import com.sitra.sitra.cheques.TipoEstado;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    private static final long USUARIO_ID = 1L;
    private static final long CLIENTE_ID = 10L;

    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private MovimientoClienteRepository movimientoRepository;
    @Mock
    private ChequeRepository chequeRepository;

    @Test
    void recalculaElSaldoAlEditarUnMovimiento() {
        Cliente cliente = clienteConSaldo("150");
        MovimientoCliente facturaInicial = movimiento("factura-venta", "100");
        MovimientoCliente cobro = movimiento("cobro-parcial", "50");
        MovimientoCliente facturaEditada = movimiento("factura-venta", "100");
        ClienteService service = new ClienteService(clienteRepository, movimientoRepository, chequeRepository);

        when(clienteRepository.findByIdAndUsuarioId(CLIENTE_ID, USUARIO_ID)).thenReturn(Optional.of(cliente));
        when(movimientoRepository.findById(30L)).thenReturn(Optional.of(facturaEditada));
        when(movimientoRepository.findByClienteIdAndUsuarioIdOrderByFechaAscIdAsc(CLIENTE_ID, USUARIO_ID))
                .thenReturn(List.of(facturaInicial, cobro, facturaEditada));

        service.editarMovimiento(CLIENTE_ID, USUARIO_ID, 30L, "factura-venta", new BigDecimal("200"),
                "A", "0001", null, null, null);

        assertEquals(new BigDecimal("250"), cliente.getSaldoActual());
        assertEquals(new BigDecimal("100"), facturaInicial.getSaldoPosterior());
        assertEquals(new BigDecimal("50"), cobro.getSaldoPosterior());
        assertEquals(new BigDecimal("250"), facturaEditada.getSaldoPosterior());
    }

    @Test
    void liberaElChequeYRecalculaElSaldoAlEliminarUnMovimiento() {
        Cliente cliente = clienteConSaldo("50");
        MovimientoCliente factura = movimiento("factura-venta", "100");
        MovimientoCliente cobroConCheque = movimiento("cobro-parcial", "50");
        cobroConCheque.setChequeId(90L);
        Cheque cheque = new Cheque();
        cheque.setTipoCheque(TipoCheque.TERCERO);
        cheque.setEstado(TipoEstado.ENDOSADO);
        ClienteService service = new ClienteService(clienteRepository, movimientoRepository, chequeRepository);

        when(clienteRepository.findByIdAndUsuarioId(CLIENTE_ID, USUARIO_ID)).thenReturn(Optional.of(cliente));
        when(movimientoRepository.findById(31L)).thenReturn(Optional.of(cobroConCheque));
        AtomicInteger consultasDeMovimientos = new AtomicInteger();
        when(movimientoRepository.findByClienteIdAndUsuarioIdOrderByFechaAscIdAsc(CLIENTE_ID, USUARIO_ID))
                .thenAnswer(invocacion -> consultasDeMovimientos.getAndIncrement() == 0
                        ? List.of(factura, cobroConCheque)
                        : List.of(factura));
        when(chequeRepository.findByIdAndUsuarioId(90L, USUARIO_ID)).thenReturn(Optional.of(cheque));

        service.eliminarMovimiento(CLIENTE_ID, USUARIO_ID, 31L);

        assertEquals(new BigDecimal("100"), cliente.getSaldoActual());
        assertEquals(new BigDecimal("100"), factura.getSaldoPosterior());
        assertEquals(TipoEstado.DISPONIBLE, cheque.getEstado());
    }

    private Cliente clienteConSaldo(String saldo) {
        Cliente cliente = new Cliente();
        cliente.setSaldoActual(new BigDecimal(saldo));
        return cliente;
    }

    private MovimientoCliente movimiento(String tipo, String monto) {
        MovimientoCliente movimiento = new MovimientoCliente(CLIENTE_ID, tipo, new BigDecimal(monto), "CMP", BigDecimal.ZERO);
        movimiento.setUsuarioId(USUARIO_ID);
        return movimiento;
    }
}
