package com.sitra.sitra.service;

import com.sitra.sitra.model.Cliente;
import com.sitra.sitra.model.MovimientoCliente;
import com.sitra.sitra.repository.ClienteRepository;
import com.sitra.sitra.repository.MovimientoClienteRepository;
import com.sitra.sitra.service.exception.ClienteValidationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.Map;

@Service
public class ClienteService {

    private ClienteRepository clienteRepository;
    private final MovimientoClienteRepository movimientoClienteRepository;

    public ClienteService(ClienteRepository clienteRepository, MovimientoClienteRepository movimientoClienteRepository) {
        this.clienteRepository = clienteRepository;
        this.movimientoClienteRepository = movimientoClienteRepository;
    }
    public Double calcularSaldoTotal(Long usuarioId) {
        // Llama al repositorio (usando la Opción 2 que vimos antes)
        Double total = clienteRepository.obtenerSaldoTotal(usuarioId);
        return (total != null) ? total : 0.0;
    }
    public String calcularSaldoTotalFormateado(Long usuarioId) {
        Double total = calcularSaldoTotal(usuarioId);
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        return "$ " + df.format(total);
    }

    public void validarUnicidad(Cliente cliente, Long usuarioId) {
        Map<String, String> errores = new HashMap<>();
        boolean esEdicion = cliente.getId() != null;

        boolean cuitDuplicado = esEdicion
                ? clienteRepository.existsByCuitAndUsuarioIdAndIdNot(cliente.getCuit(), usuarioId, cliente.getId())
                : clienteRepository.existsByCuitAndUsuarioId(cliente.getCuit(), usuarioId);

        if (cuitDuplicado) {
            errores.put("cuit", "Ya existe un cliente con ese CUIT.");
        }

        boolean razonSocialDuplicada = esEdicion
                ? clienteRepository.existsByRazonSocialIgnoreCaseAndUsuarioIdAndIdNot(cliente.getRazonSocial(), usuarioId, cliente.getId())
                : clienteRepository.existsByRazonSocialIgnoreCaseAndUsuarioId(cliente.getRazonSocial(), usuarioId);

        if (razonSocialDuplicada) {
            errores.put("razonSocial", "Ya existe un cliente con esa razón social.");
        }

        if (!errores.isEmpty()) {
            throw new ClienteValidationException(errores);
        }
    }

    @Transactional
    public MovimientoCliente registrarMovimiento(Long clienteId, Long usuarioId, String tipo, BigDecimal monto,
                                                 String tipoFactura, String numeroFactura) {
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(clienteId, usuarioId).orElseThrow();
        BigDecimal saldoActual = cliente.getSaldoActual() == null ? BigDecimal.ZERO : cliente.getSaldoActual();
        BigDecimal montoMovimiento;

        switch (tipo) {
            case "cobro-parcial" -> {
                validarMonto(monto);
                montoMovimiento = monto;
                saldoActual = saldoActual.subtract(monto);
            }
            case "factura-venta" -> {
                validarMonto(monto);
                montoMovimiento = monto;
                saldoActual = saldoActual.add(monto);
            }
            case "cobro-total" -> {
                if (saldoActual.signum() <= 0) throw new IllegalArgumentException("No hay deuda pendiente para cobrar.");
                montoMovimiento = saldoActual;
                saldoActual = BigDecimal.ZERO;
            }
            default -> throw new IllegalArgumentException("Tipo de movimiento inválido.");
        }

        cliente.setSaldoActual(saldoActual);
        clienteRepository.save(cliente);
        String comprobante = crearComprobante(tipo, tipoFactura, numeroFactura);
        MovimientoCliente movimiento = new MovimientoCliente(clienteId, tipo, montoMovimiento, comprobante, saldoActual);
        movimiento.setUsuarioId(usuarioId);
        return movimientoClienteRepository.save(movimiento);
    }

    @Transactional
    public void editarMovimiento(Long clienteId, Long usuarioId, Long movimientoId, String tipo, BigDecimal monto,
                                 String tipoFactura, String numeroFactura) {
        MovimientoCliente movimiento = obtenerMovimientoDelCliente(clienteId, usuarioId, movimientoId);
        validarTipoYMonto(tipo, monto);
        movimiento.setTipo(tipo);
        movimiento.setMonto(monto);
        movimiento.setComprobante(crearComprobante(tipo, tipoFactura, numeroFactura));
        recalcularSaldos(clienteId, usuarioId);
    }

    @Transactional
    public void eliminarMovimiento(Long clienteId, Long usuarioId, Long movimientoId) {
        movimientoClienteRepository.delete(obtenerMovimientoDelCliente(clienteId, usuarioId, movimientoId));
        recalcularSaldos(clienteId, usuarioId);
    }

    private MovimientoCliente obtenerMovimientoDelCliente(Long clienteId, Long usuarioId, Long movimientoId) {
        MovimientoCliente movimiento = movimientoClienteRepository.findById(movimientoId).orElseThrow();
        if (!clienteId.equals(movimiento.getClienteId()) || !usuarioId.equals(movimiento.getUsuarioId())) {
            throw new IllegalArgumentException("El movimiento no pertenece al cliente.");
        }
        return movimiento;
    }

    private void validarTipoYMonto(String tipo, BigDecimal monto) {
        if (!"cobro-parcial".equals(tipo) && !"cobro-total".equals(tipo) && !"factura-venta".equals(tipo)) {
            throw new IllegalArgumentException("Tipo de movimiento inválido.");
        }
        validarMonto(monto);
    }

    private void recalcularSaldos(Long clienteId, Long usuarioId) {
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(clienteId, usuarioId).orElseThrow();
        var movimientos = movimientoClienteRepository.findByClienteIdAndUsuarioIdOrderByFechaAscIdAsc(clienteId, usuarioId);
        BigDecimal saldoActual = cliente.getSaldoActual() == null ? BigDecimal.ZERO : cliente.getSaldoActual();

        // Se recupera el saldo anterior al primer movimiento y se vuelve a aplicar cada movimiento en orden.
        for (MovimientoCliente movimiento : movimientos) {
            saldoActual = saldoActual.subtract(impacto(movimiento));
        }
        for (MovimientoCliente movimiento : movimientos) {
            saldoActual = saldoActual.add(impacto(movimiento));
            movimiento.setSaldoPosterior(saldoActual);
        }
        cliente.setSaldoActual(saldoActual);
    }

    private BigDecimal impacto(MovimientoCliente movimiento) {
        return "factura-venta".equals(movimiento.getTipo())
                ? movimiento.getMonto()
                : movimiento.getMonto().negate();
    }

    private void validarMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) throw new IllegalArgumentException("El monto debe ser mayor a cero.");
    }

    private String crearComprobante(String tipo, String tipoFactura, String numeroFactura) {
        String prefijo = "factura-venta".equals(tipo) ? "FCV" : "REC";
        if ("factura-venta".equals(tipo) && numeroFactura != null && !numeroFactura.isBlank()) {
            return (tipoFactura == null || tipoFactura.isBlank() ? "A" : tipoFactura) + "-" + numeroFactura;
        }
        return prefijo + "-" + String.valueOf(System.currentTimeMillis()).substring(5);
    }
}
