package com.sitra.sitra.proveedor;

import com.sitra.sitra.cheques.Cheque;
import com.sitra.sitra.cheques.TipoCheque;
import com.sitra.sitra.cheques.TipoEstado;
import com.sitra.sitra.cheques.ChequeRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;

@Service
public class ProveedorService {
    private final ProveedorRepository proveedorRepository;
    private final MovimientoProveedorRepository movimientoProveedorRepository;
    private final ChequeRepository chequeRepository;

    public ProveedorService(ProveedorRepository proveedorRepository,
                            MovimientoProveedorRepository movimientoProveedorRepository,
                            ChequeRepository chequeRepository) {
        this.proveedorRepository = proveedorRepository;
        this.movimientoProveedorRepository = movimientoProveedorRepository;
        this.chequeRepository = chequeRepository;
    }

    public void save(Proveedor proveedor){
        proveedorRepository.save(proveedor);
    }
    public Double calcularSaldoTotal(Long usuarioId) {
        // Llama al repositorio (usando la Opción 2 que vimos antes)
        Double total = proveedorRepository.obtenerSaldoTotal(usuarioId);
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

    @Transactional
    public MovimientoProveedor registrarMovimiento(String cuit, Long usuarioId, String tipo, BigDecimal monto,
                                                    String tipoFactura, String numeroFactura, String formaPago,
                                                    String bancoPago, Long chequeId) {
        Proveedor proveedor = proveedorRepository.findByCuitAndUsuarioId(cuit, usuarioId).orElseThrow();
        BigDecimal saldoActual = proveedor.getSaldoActual() == null ? BigDecimal.ZERO : proveedor.getSaldoActual();
        BigDecimal montoMovimiento;

        switch (tipo) {
            case "factura-compra" -> {
                validarMonto(monto);
                montoMovimiento = monto;
                saldoActual = saldoActual.subtract(monto);
            }
            case "pago-parcial" -> {
                validarMonto(monto);
                montoMovimiento = monto;
                saldoActual = saldoActual.add(monto);
            }
            case "pago-total" -> {
                montoMovimiento = saldoActual.abs();
                saldoActual = BigDecimal.ZERO;
            }
            default -> throw new IllegalArgumentException("Tipo de movimiento inválido.");
        }

        Cheque cheque = validarFormaPago(tipo, usuarioId, formaPago, bancoPago, chequeId, null);
        proveedor.setSaldoActual(saldoActual);
        proveedorRepository.save(proveedor);
        MovimientoProveedor movimiento = new MovimientoProveedor(
                cuit, tipo, montoMovimiento, crearComprobante(tipo, tipoFactura, numeroFactura), saldoActual);
        movimiento.setUsuarioId(usuarioId);
        movimiento.setFormaPago(esPago(tipo) ? formaPago : null);
        movimiento.setBancoPago("transferencia".equals(formaPago) ? bancoPago.trim() : null);
        movimiento.setChequeId(cheque == null ? null : cheque.getId());
        if (cheque != null) {
            marcarChequeComoEntregado(cheque);
            chequeRepository.save(cheque);
        }
        return movimientoProveedorRepository.save(movimiento);
    }

    @Transactional
    public void editarMovimiento(String cuit, Long usuarioId, Long movimientoId, String tipo, BigDecimal monto,
                                 String tipoFactura, String numeroFactura, String formaPago,
                                 String bancoPago, Long chequeId) {
        MovimientoProveedor movimiento = obtenerMovimientoDelProveedor(cuit, usuarioId, movimientoId);
        Proveedor proveedor = proveedorRepository.findByCuitAndUsuarioId(cuit, usuarioId).orElseThrow();
        BigDecimal saldoInicial = obtenerSaldoInicial(proveedor,
                movimientoProveedorRepository.findByProveedorCuitAndUsuarioIdOrderByFechaAscIdAsc(cuit, usuarioId));
        Long chequeAnteriorId = movimiento.getChequeId();
        validarTipoYMonto(tipo, monto);
        Cheque cheque = validarFormaPago(tipo, usuarioId, formaPago, bancoPago, chequeId, movimiento.getChequeId());
        movimiento.setTipo(tipo);
        movimiento.setMonto(monto);
        movimiento.setComprobante(crearComprobante(tipo, tipoFactura, numeroFactura));
        movimiento.setFormaPago(esPago(tipo) ? formaPago : null);
        movimiento.setBancoPago("transferencia".equals(formaPago) ? bancoPago.trim() : null);
        movimiento.setChequeId(cheque == null ? null : cheque.getId());
        if (chequeAnteriorId != null && (cheque == null || !chequeAnteriorId.equals(cheque.getId()))) {
            liberarCheque(chequeAnteriorId, usuarioId);
        }
        if (cheque != null) {
            marcarChequeComoEntregado(cheque);
            chequeRepository.save(cheque);
        }
        recalcularSaldos(cuit, usuarioId, saldoInicial);
    }

    @Transactional
    public void eliminarMovimiento(String cuit, Long usuarioId, Long movimientoId) {
        MovimientoProveedor movimiento = obtenerMovimientoDelProveedor(cuit, usuarioId, movimientoId);
        Proveedor proveedor = proveedorRepository.findByCuitAndUsuarioId(cuit, usuarioId).orElseThrow();
        BigDecimal saldoInicial = obtenerSaldoInicial(proveedor,
                movimientoProveedorRepository.findByProveedorCuitAndUsuarioIdOrderByFechaAscIdAsc(cuit, usuarioId));
        movimientoProveedorRepository.delete(movimiento);
        liberarCheque(movimiento.getChequeId(), usuarioId);
        recalcularSaldos(cuit, usuarioId, saldoInicial);
    }

    private MovimientoProveedor obtenerMovimientoDelProveedor(String cuit, Long usuarioId, Long movimientoId) {
        MovimientoProveedor movimiento = movimientoProveedorRepository.findById(movimientoId).orElseThrow();
        if (!cuit.equals(movimiento.getProveedorCuit()) || !usuarioId.equals(movimiento.getUsuarioId())) {
            throw new IllegalArgumentException("El movimiento no pertenece al proveedor.");
        }
        return movimiento;
    }

    private void validarTipoYMonto(String tipo, BigDecimal monto) {
        if (!"factura-compra".equals(tipo) && !"pago-parcial".equals(tipo) && !"pago-total".equals(tipo)) {
            throw new IllegalArgumentException("Tipo de movimiento inválido.");
        }
        validarMonto(monto);
    }

    private BigDecimal obtenerSaldoInicial(Proveedor proveedor, List<MovimientoProveedor> movimientos) {
        return movimientos.stream()
                .map(this::impacto)
                .reduce(proveedor.getSaldoActual() == null ? BigDecimal.ZERO : proveedor.getSaldoActual(), BigDecimal::subtract);
    }

    private void recalcularSaldos(String cuit, Long usuarioId, BigDecimal saldoInicial) {
        Proveedor proveedor = proveedorRepository.findByCuitAndUsuarioId(cuit, usuarioId).orElseThrow();
        var movimientos = movimientoProveedorRepository.findByProveedorCuitAndUsuarioIdOrderByFechaAscIdAsc(cuit, usuarioId);
        BigDecimal saldoActual = saldoInicial;
        for (MovimientoProveedor movimiento : movimientos) {
            saldoActual = saldoActual.add(impacto(movimiento));
            movimiento.setSaldoPosterior(saldoActual);
        }
        proveedor.setSaldoActual(saldoActual);
    }

    private BigDecimal impacto(MovimientoProveedor movimiento) {
        return "factura-compra".equals(movimiento.getTipo())
                ? movimiento.getMonto().negate()
                : movimiento.getMonto();
    }

    private void validarMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        }
    }

    private Cheque validarFormaPago(String tipo, Long usuarioId, String formaPago, String bancoPago, Long chequeId,
                                    Long chequeActualId) {
        if (!esPago(tipo)) return null;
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

    private boolean esPago(String tipo) {
        return "pago-parcial".equals(tipo) || "pago-total".equals(tipo);
    }

    private String crearComprobante(String tipo, String tipoFactura, String numeroFactura) {
        if (numeroFactura != null && !numeroFactura.isBlank()) {
            return (tipoFactura == null || tipoFactura.isBlank() ? "A" : tipoFactura) + "-" + numeroFactura;
        }
        return "factura-compra".equals(tipo) ? "FCC-S/N" : "PAG";
    }
}
