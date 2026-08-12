package com.sitra.sitra.clientes;

import jakarta.persistence.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.math.BigDecimal;

@Entity
@Table(name = "clientes", uniqueConstraints = @UniqueConstraint(
        name = "uk_clientes_usuario_cuit",
        columnNames = {"usuario_id", "cuit"}
))
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cdoCliente")
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false, length = 100)
    private String razonSocial;

    @Column(nullable = false, length = 20)
    private String cuit;

    private String telefono;
    private String email;
    private String direccion;
    private String ciudad;
    private String provincia;
    private String pais;
    private String codigoPostal;

    @Enumerated(EnumType.STRING)
    private TipoResponsabilidadAfip tipo_responsabilidad_afip;

    @Column(nullable = false)
    private BigDecimal saldoActual = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean activo = true;

    public Cliente(){}

    public Cliente(String razonSocial, String cuit, String telefono, String email, String direccion, TipoResponsabilidadAfip tipoAfip) {
        this.razonSocial = razonSocial;
        this.cuit = cuit;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.tipo_responsabilidad_afip = tipoAfip;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public void setRazonSocial(String nombreCliente) {
        this.razonSocial = nombreCliente;
    }

    public String getCuit() {
        return cuit;
    }

    public void setCuit(String cuit) {
        this.cuit = cuit;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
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

    public TipoResponsabilidadAfip getTipoAfip() {
        return tipo_responsabilidad_afip;
    }

    public void setTipoAfip(TipoResponsabilidadAfip tipoAfip) {
        this.tipo_responsabilidad_afip = tipoAfip;
    }

    public BigDecimal getSaldoActual() {
        return saldoActual;
    }

    public String getSaldoActualFormateado() {
        if (saldoActual == null) return "-";
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0.00", symbols);
        boolean negativo = saldoActual.signum() < 0;
        String formatted = df.format(saldoActual.abs());
        return (negativo ? "-$ " : "$ ") + formatted;
    }

    public void setSaldoActual(BigDecimal saldoActual) {
        this.saldoActual = saldoActual;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

}
