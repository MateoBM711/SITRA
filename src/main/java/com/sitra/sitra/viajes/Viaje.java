package com.sitra.sitra.viajes;

import com.sitra.sitra.camiones.Camion;
import com.sitra.sitra.choferes.Chofer;
import com.sitra.sitra.clientes.Cliente;
import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "viajes")
public class Viaje {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @OneToOne
    @JoinColumn(name = "camion_id")
    private Camion camion;

    @OneToOne
    @JoinColumn(name = "chofer_id")
    private Chofer chofer;

    @OneToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;
    private String origen;
    private String destino;
    private Double kilometros;
    private Double litrosCombustible;
    private Double precioCombustible;
    // Se conserva el nombre de columna anterior para no perder los valores ya almacenados.
    @Column(name = "monto_cobrado")
    private Double ingresoBruto;

    @Column(name = "porcentaje_pago_chofer")
    private Double porcentajePagoChofer = 15.0;

    @Column(nullable = false)
    private boolean activo = true;

    public Viaje(){}

    public Viaje(Camion camion, Chofer chofer, Cliente cliente, LocalDate fecha, String origen, String destino, Double kilometros, Double precioCombustible, Double ingresoBruto) {
        this.camion = camion;
        this.chofer = chofer;
        this.cliente = cliente;
        this.fecha = fecha;
        this.origen = origen;
        this.destino = destino;
        this.kilometros = kilometros;
        this.precioCombustible = precioCombustible;
        this.ingresoBruto = ingresoBruto;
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

    public Chofer getChofer() {
        return chofer;
    }

    public void setChofer(Chofer chofer) {
        this.chofer = chofer;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public Double getKilometros() {
        return kilometros;
    }

    public void setKilometros(Double kilometros) {
        this.kilometros = kilometros;
    }

    public Double getLitrosCombustible() {
        return litrosCombustible;
    }

    public void setLitrosCombustible(Double litrosCombustible) {
        this.litrosCombustible = litrosCombustible;
    }

    /**
     * Consumo expresado en litros cada 100 km: litros / (kilómetros / 100).
     */
    @Transient
    public Double getConsumoCombustible() {
        if (litrosCombustible == null || kilometros == null || kilometros <= 0) {
            return null;
        }
        return litrosCombustible / (kilometros / 100.0);
    }

    /**
     * Importe a pagar al chofer según el porcentaje seleccionado del ingreso bruto.
     */
    @Transient
    public Double getGastoCombustible() {
        if (litrosCombustible == null || precioCombustible == null) {
            return null;
        }
        return litrosCombustible * precioCombustible;
    }

    @Transient
    public Double getGastoChofer() {
        return ingresoBruto == null ? null : ingresoBruto * (getPorcentajePagoChofer() / 100.0);
    }

    public Double getPorcentajePagoChofer() {
        return porcentajePagoChofer == null ? 15.0 : porcentajePagoChofer;
    }

    public void setPorcentajePagoChofer(Double porcentajePagoChofer) {
        this.porcentajePagoChofer = porcentajePagoChofer;
    }

    public Double getPrecioCombustible() {
        return precioCombustible;
    }

    public void setPrecioCombustible(Double precioCombustible) {
        this.precioCombustible = precioCombustible;
    }

    public Camion getCamion() {
        return camion;
    }

    public void setCamion(Camion camion) {
        this.camion = camion;
    }

    public Double getIngresoBruto() {
        return ingresoBruto;
    }

    public void setIngresoBruto(Double ingresoBruto) {
        this.ingresoBruto = ingresoBruto;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
