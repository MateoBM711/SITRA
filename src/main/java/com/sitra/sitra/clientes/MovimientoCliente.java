package com.sitra.sitra.clientes;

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
@Table(name = "movimientos_cliente")
public class MovimientoCliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false)
    private String comprobante;

    @Column(name = "forma_pago")
    private String formaPago;

    @Column(name = "banco_pago")
    private String bancoPago;

    @Column(name = "cheque_id")
    private Long chequeId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoPosterior;

    public MovimientoCliente() {
    }

    public MovimientoCliente(Long clienteId, String tipo, BigDecimal monto, String comprobante, BigDecimal saldoPosterior) {
        this.clienteId = clienteId;
        this.tipo = tipo;
        this.monto = monto;
        this.comprobante = comprobante;
        this.saldoPosterior = saldoPosterior;
        this.fecha = LocalDateTime.now();
    }

    public String getFechaFormateada() {
        return fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public Long getId() {
        return id;
    }

    public Long getClienteId() {
        return clienteId;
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

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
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

    public String getTipoDescripcion() {
        return switch (tipo) {
            case "factura-venta" -> "Factura de venta";
            case "cobro-total" -> "Cobro total";
            default -> "Cobro parcial";
        };
    }

    public String getTipoClase() {
        return "factura-venta".equals(tipo) ? "movimiento-tipo--factura" : "movimiento-tipo--cobro";
    }

    public String getMontoClase() {
        return "factura-venta".equals(tipo) ? "text-red-600" : "text-emerald-600";
    }

    public String getMontoFormateado() {
        return ("factura-venta".equals(tipo) ? "+" : "-") + formatearMonto(monto);
    }

    public String getComprobante() {
        return comprobante;
    }

    public String getSaldoPosteriorFormateado() {
        return formatearMonto(saldoPosterior);
    }

    public BigDecimal getSaldoPosterior() {
        return saldoPosterior;
    }

    private String formatearMonto(BigDecimal valor) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        return (valor.signum() < 0 ? "-$ " : "$ ") + format.format(valor.abs());
    }
}
