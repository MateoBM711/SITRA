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
    public Double calcularSaldoTotal() {
        // Llama al repositorio (usando la Opción 2 que vimos antes)
        Double total = proveedorRepository.obtenerSaldoTotal();
        return (total != null) ? total : 0.0;
    }
    public String calcularSaldoTotalFormateado() {
        Double total = calcularSaldoTotal();
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        return "$ " + df.format(total);
    }

    @Transactional
    public MovimientoProveedor registrarMovimiento(String cuit, String tipo, BigDecimal monto) {
        Proveedor proveedor = proveedorRepository.findById(cuit).orElseThrow();
        BigDecimal saldoActual = proveedor.getSaldoActual() == null ? BigDecimal.ZERO : proveedor.getSaldoActual();
        BigDecimal montoMovimiento;

        switch (tipo) {
            case "factura-compra" -> {
                validarMonto(monto);
                montoMovimiento = monto;
                saldoActual = saldoActual.add(monto);
            }
            case "pago-parcial" -> {
                validarMonto(monto);
                montoMovimiento = monto;
                saldoActual = saldoActual.subtract(monto);
            }
            case "pago-total" -> {
                montoMovimiento = saldoActual.abs();
                saldoActual = BigDecimal.ZERO;
            }
            default -> throw new IllegalArgumentException("Tipo de movimiento inválido.");
        }

        proveedor.setSaldoActual(saldoActual);
        proveedorRepository.save(proveedor);
        return movimientoProveedorRepository.save(new MovimientoProveedor(cuit, tipo, montoMovimiento, saldoActual));
    }

    private void validarMonto(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        }
    }
}
