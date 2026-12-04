package com.sitra.sitra.clientes;

import com.sitra.sitra.cheques.Cheque;
import com.sitra.sitra.cheques.ChequeRepository;
import com.sitra.sitra.cheques.TipoCheque;
import com.sitra.sitra.cheques.TipoEstado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ClienteService {

    private ClienteRepository clienteRepository;
    private final MovimientoClienteRepository movimientoClienteRepository;
    private final ChequeRepository chequeRepository;

    public ClienteService(ClienteRepository clienteRepository, MovimientoClienteRepository movimientoClienteRepository,
                          ChequeRepository chequeRepository) {
        this.clienteRepository = clienteRepository;
        this.movimientoClienteRepository = movimientoClienteRepository;
        this.chequeRepository = chequeRepository;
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
                                                 String tipoFactura, String numeroFactura, String formaPago,
                                                 String bancoPago, Long chequeId) {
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
        Cheque cheque = validarFormaPago(tipo, usuarioId, formaPago, bancoPago, chequeId, null);
        String comprobante = crearComprobante(tipo, tipoFactura, numeroFactura);
        MovimientoCliente movimiento = new MovimientoCliente(clienteId, tipo, montoMovimiento, comprobante, saldoActual);
        movimiento.setUsuarioId(usuarioId);
        movimiento.setFormaPago(esCobro(tipo) ? formaPago : null);
        movimiento.setBancoPago("transferencia".equals(formaPago) ? bancoPago.trim() : null);
        movimiento.setChequeId(cheque == null ? null : cheque.getId());
        if (cheque != null) {
            marcarChequeComoEntregado(cheque);
            chequeRepository.save(cheque);
        }
        return movimientoClienteRepository.save(movimiento);
    }

    @Transactional
    public void editarMovimiento(Long clienteId, Long usuarioId, Long movimientoId, String tipo, BigDecimal monto,
                                 String tipoFactura, String numeroFactura, String formaPago,
                                 String bancoPago, Long chequeId) {
        MovimientoCliente movimiento = obtenerMovimientoDelCliente(clienteId, usuarioId, movimientoId);
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(clienteId, usuarioId).orElseThrow();
        BigDecimal saldoInicial = obtenerSaldoInicial(cliente,
                movimientoClienteRepository.findByClienteIdAndUsuarioIdOrderByFechaAscIdAsc(clienteId, usuarioId));
        Long chequeAnteriorId = movimiento.getChequeId();
        validarTipoYMonto(tipo, monto);
        Cheque cheque = validarFormaPago(tipo, usuarioId, formaPago, bancoPago, chequeId, movimiento.getChequeId());
        movimiento.setTipo(tipo);
        movimiento.setMonto(monto);
        movimiento.setComprobante(crearComprobante(tipo, tipoFactura, numeroFactura));
        movimiento.setFormaPago(esCobro(tipo) ? formaPago : null);
        movimiento.setBancoPago("transferencia".equals(formaPago) ? bancoPago.trim() : null);
        movimiento.setChequeId(cheque == null ? null : cheque.getId());
        if (chequeAnteriorId != null && (cheque == null || !chequeAnteriorId.equals(cheque.getId()))) {
            liberarCheque(chequeAnteriorId, usuarioId);
        }
        if (cheque != null) {
            marcarChequeComoEntregado(cheque);
            chequeRepository.save(cheque);
        }
        recalcularSaldos(clienteId, usuarioId, saldoInicial);
    }

    @Transactional
    public void eliminarMovimiento(Long clienteId, Long usuarioId, Long movimientoId) {
        MovimientoCliente movimiento = obtenerMovimientoDelCliente(clienteId, usuarioId, movimientoId);
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(clienteId, usuarioId).orElseThrow();
        BigDecimal saldoInicial = obtenerSaldoInicial(cliente,
                movimientoClienteRepository.findByClienteIdAndUsuarioIdOrderByFechaAscIdAsc(clienteId, usuarioId));
        movimientoClienteRepository.delete(movimiento);
        liberarCheque(movimiento.getChequeId(), usuarioId);
        recalcularSaldos(clienteId, usuarioId, saldoInicial);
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

    private BigDecimal obtenerSaldoInicial(Cliente cliente, List<MovimientoCliente> movimientos) {
        return movimientos.stream()
                .map(this::impacto)
                .reduce(cliente.getSaldoActual() == null ? BigDecimal.ZERO : cliente.getSaldoActual(), BigDecimal::subtract);
    }

    private void recalcularSaldos(Long clienteId, Long usuarioId, BigDecimal saldoInicial) {
        Cliente cliente = clienteRepository.findByIdAndUsuarioId(clienteId, usuarioId).orElseThrow();
        var movimientos = movimientoClienteRepository.findByClienteIdAndUsuarioIdOrderByFechaAscIdAsc(clienteId, usuarioId);
        BigDecimal saldoActual = saldoInicial;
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

    private Cheque validarFormaPago(String tipo, Long usuarioId, String formaPago, String bancoPago, Long chequeId,
                                    Long chequeActualId) {
        if (!esCobro(tipo)) return null;
        if (!"efectivo".equals(formaPago) && !"transferencia".equals(formaPago) && !"cheque".equals(formaPago)) {
            throw new IllegalArgumentException("Seleccioná una forma de pago válida.");
        }
        if ("transferencia".equals(formaPago) && (bancoPago == null || bancoPago.isBlank())) {
            throw new IllegalArgumentException("Indicá el banco de la transferencia.");
        }
        if (!"cheque".equals(formaPago)) return null;
        if (chequeId == null) throw new IllegalArgumentException("Seleccioná un cheque.");

        Cheque cheque = chequeRepository.findByIdAndUsuarioId(chequeId, usuarioId).orElseThrow();
        boolean esChequeActual = chequeId.equals(chequeActualId);
        if (cheque.getEstado() != TipoEstado.DISPONIBLE && !esChequeActual) {
            throw new IllegalArgumentException("El cheque seleccionado no está disponible.");
        }
        return cheque;
    }

    private void marcarChequeComoEntregado(Cheque cheque) {
        cheque.setEstado(cheque.getTipoCheque() == TipoCheque.PROPIO
                ? TipoEstado.ENTREGADO
                : TipoEstado.ENDOSADO);
    }

    private void liberarCheque(Long chequeId, Long usuarioId) {
        if (chequeId == null) {
            return;
        }
        chequeRepository.findByIdAndUsuarioId(chequeId, usuarioId).ifPresent(cheque -> {
            if (cheque.getEstado() == TipoEstado.ENTREGADO || cheque.getEstado() == TipoEstado.ENDOSADO) {
                cheque.setEstado(TipoEstado.DISPONIBLE);
                chequeRepository.save(cheque);
            }
        });
    }

    private boolean esCobro(String tipo) {
        return "cobro-parcial".equals(tipo) || "cobro-total".equals(tipo);
    }

    private String crearComprobante(String tipo, String tipoFactura, String numeroFactura) {
        String prefijo = "factura-venta".equals(tipo) ? "FCV" : "REC";
        if (numeroFactura != null && !numeroFactura.isBlank()) {
            return (tipoFactura == null || tipoFactura.isBlank() ? "A" : tipoFactura) + "-" + numeroFactura;
        }
        return prefijo + "-" + String.valueOf(System.currentTimeMillis()).substring(5);
    }
}
