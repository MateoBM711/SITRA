package com.sitra.sitra.proveedor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "movimientos_proveedor")
public class MovimientoProveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "proveedor_cuit", nullable = false)
    private String proveedorCuit;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monto;

    @Column
    private String comprobante;

    @Column(name = "forma_pago")
    private String formaPago;

    @Column(name = "banco_pago")
    private String bancoPago;

    @Column(name = "cheque_id")
    private Long chequeId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoPosterior;

    public MovimientoProveedor() {
    }

    public MovimientoProveedor(String proveedorCuit, String tipo, BigDecimal monto, String comprobante, BigDecimal saldoPosterior) {
        this.proveedorCuit = proveedorCuit;
        this.tipo = tipo;
        this.monto = monto;
        this.comprobante = comprobante;
        this.saldoPosterior = saldoPosterior;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getProveedorCuit() {
        return proveedorCuit;
    }

    public void setProveedorCuit(String proveedorCuit) {
        this.proveedorCuit = proveedorCuit;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getComprobante() {
        return comprobante == null || comprobante.isBlank() ? "-" : comprobante;
    }

    public void setComprobante(String comprobante) {
        this.comprobante = comprobante;
    }

    public String getFormaPago() {
        return formaPago;
    }

    public void setFormaPago(String formaPago) {
        this.formaPago = formaPago;
    }

    public String getBancoPago() {
        return bancoPago;
    }

    public void setBancoPago(String bancoPago) {
        this.bancoPago = bancoPago;
    }

    public Long getChequeId() {
        return chequeId;
    }

    public void setChequeId(Long chequeId) {
        this.chequeId = chequeId;
    }

    public void setSaldoPosterior(BigDecimal saldoPosterior) {
        this.saldoPosterior = saldoPosterior;
    }

    public BigDecimal getSaldoPosterior() {
        return saldoPosterior;
    }

    public String getTipoDescripcion() {
        return switch (tipo) {
            case "factura-compra" -> "Factura de compra";
            case "pago-parcial" -> "Pago parcial";
            case "pago-total" -> "Pago total";
            default -> tipo;
        };
    }

    public String getFechaFormateada() {
        return fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getTipoClase() {
        return "factura-compra".equals(tipo) ? "movimiento-tipo--carga" : "movimiento-tipo--pago";
    }

    public String getMontoClase() {
        return "factura-compra".equals(tipo) ? "" : "text-emerald-600";
    }

    public String getMontoFormateado() {
        return ("factura-compra".equals(tipo) ? "-" : "+") + formatearMonto(monto);
    }

    public String getSaldoPosteriorFormateado() {
        return formatearMonto(saldoPosterior);
    }

    private String formatearMonto(BigDecimal valor) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        return (valor.signum() < 0 ? "-$ " : "$ ") + format.format(valor.abs());
    }
}
