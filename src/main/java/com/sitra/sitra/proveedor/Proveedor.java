package com.sitra.sitra.proveedor;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

@Entity
@Table(name = "proveedores")
public class Proveedor {
    @Id
    @Column(name="cuit")
    private String cuit;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false, length = 100)
    private String razonSocial;

    private String telefono;
    private String email;
    private String direccion;
    private String ciudad;
    private String provincia;
    private String pais;
    private String codigoPostal;

    @Column(nullable = false)
    private BigDecimal saldoActual = BigDecimal.ZERO;

    private BigDecimal saldoLimite;

    @Column(nullable = false)
    private boolean activo = true;

    public Proveedor(){}

    public Proveedor(String cuit, String razonSocial, String direccion, String telefono, String email, BigDecimal saldoActual, BigDecimal saldoLimite) {
        this.cuit = cuit;
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.saldoActual = saldoActual;
        this.saldoLimite = saldoLimite;
    }

    public String getCuit() {
        return cuit;
    }

    public void setCuit(String cuit) {
        this.cuit = cuit;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Devuelve el teléfono agrupado como código de país, característica y número.
     */
    public String getTelefonoFormateado() {
        if (telefono == null || telefono.isBlank()) {
            return "-";
        }

        String digitos = telefono.replaceAll("\\D", "");
        if (digitos.length() < 3) {
            return telefono;
        }

        return "+" + digitos.substring(0, 2)
                + " " + digitos.substring(2, 3)
                + " " + digitos.substring(3);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getSaldoActual() {
        return saldoActual;
    }

    public String saldoFormateado(BigDecimal saldo) {
        if (saldo == null) return "-";
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        boolean negativo = saldo.signum() < 0;
        String formatted = df.format(saldo.abs());
        return (negativo ? "-$ " : "$ ") + formatted;
    }

    public void setSaldoActual(BigDecimal saldoActual) {
        this.saldoActual = saldoActual;
    }

    public BigDecimal getSaldoLimite() {
        return saldoLimite;
    }

    /**
     * Crédito aún utilizable del proveedor. El saldo actual es negativo cuando
     * existe deuda, por lo que se descuenta su valor absoluto del límite.
     */
    public BigDecimal getSaldoDisponible() {
        if (saldoLimite == null) {
            return null;
        }

        BigDecimal saldoDeuda = saldoActual == null || saldoActual.signum() >= 0
                ? BigDecimal.ZERO
                : saldoActual.abs();
        return saldoLimite.subtract(saldoDeuda);
    }

    public void setSaldoLimite(BigDecimal saldoLimite) {
        this.saldoLimite = saldoLimite;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getProvincia() {
        return provincia;
    }

    public void setProvincia(String provincia) {
        this.provincia = provincia;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }
}
