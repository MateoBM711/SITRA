package com.sitra.sitra.service;

import com.sitra.sitra.model.Proveedor;
import com.sitra.sitra.model.MovimientoProveedor;
import com.sitra.sitra.repository.MovimientoProveedorRepository;
import com.sitra.sitra.repository.ProveedorRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

@Service
public class ProveedorService {
    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private MovimientoProveedorRepository movimientoProveedorRepository;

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
                                                    String tipoFactura, String numeroFactura) {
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

        proveedor.setSaldoActual(saldoActual);
        proveedorRepository.save(proveedor);
        MovimientoProveedor movimiento = new MovimientoProveedor(
                cuit, tipo, montoMovimiento, crearComprobante(tipo, tipoFactura, numeroFactura), saldoActual);
        movimiento.setUsuarioId(usuarioId);
        return movimientoProveedorRepository.save(movimiento);
    }

    @Transactional
    public void editarMovimiento(String cuit, Long usuarioId, Long movimientoId, String tipo, BigDecimal monto,
                                 String tipoFactura, String numeroFactura) {
        MovimientoProveedor movimiento = obtenerMovimientoDelProveedor(cuit, usuarioId, movimientoId);
        validarTipoYMonto(tipo, monto);
        movimiento.setTipo(tipo);
        movimiento.setMonto(monto);
        movimiento.setComprobante(crearComprobante(tipo, tipoFactura, numeroFactura));
        recalcularSaldos(cuit, usuarioId);
    }

    @Transactional
    public void eliminarMovimiento(String cuit, Long usuarioId, Long movimientoId) {
        movimientoProveedorRepository.delete(obtenerMovimientoDelProveedor(cuit, usuarioId, movimientoId));
        recalcularSaldos(cuit, usuarioId);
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

    private void recalcularSaldos(String cuit, Long usuarioId) {
        Proveedor proveedor = proveedorRepository.findByCuitAndUsuarioId(cuit, usuarioId).orElseThrow();
        var movimientos = movimientoProveedorRepository.findByProveedorCuitAndUsuarioIdOrderByFechaAscIdAsc(cuit, usuarioId);
        BigDecimal saldoActual = proveedor.getSaldoActual() == null ? BigDecimal.ZERO : proveedor.getSaldoActual();

        for (MovimientoProveedor movimiento : movimientos) {
            saldoActual = saldoActual.subtract(impacto(movimiento));
        }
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

    private String crearComprobante(String tipo, String tipoFactura, String numeroFactura) {
        if ("factura-compra".equals(tipo) && numeroFactura != null && !numeroFactura.isBlank()) {
            return (tipoFactura == null || tipoFactura.isBlank() ? "A" : tipoFactura) + "-" + numeroFactura;
        }
        return "factura-compra".equals(tipo) ? "FCC-S/N" : "PAG";
    }
}
