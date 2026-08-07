package com.sitra.sitra.documento;

import com.sitra.sitra.camiones.Camion;
import com.sitra.sitra.camiones.TipoDocumento;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "documentos")
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDocumento tipo;

    private String numeroDocumento;

    private LocalDate fechaEmision;

    @Column(nullable = false)
    private LocalDate fechaVencimiento;

    @ManyToOne
    @JoinColumn(name = "camion_id", nullable = false)
    private Camion camion;

    @Column(nullable = false)
    private boolean activo = true;

    public Documento() {}

    public Documento(TipoDocumento tipo, LocalDate fechaVencimiento, Camion camion) {
        this.tipo = tipo;
        this.fechaVencimiento = fechaVencimiento;
        this.camion = camion;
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

    public TipoDocumento getTipo() {
        return tipo;
    }

    public void setTipo(TipoDocumento tipo) {
        this.tipo = tipo;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public Camion getCamion() {
        return camion;
    }

    public void setCamion(Camion camion) {
        this.camion = camion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean isVencido() {
        return activo
                && fechaVencimiento != null
                && fechaVencimiento.isBefore(LocalDate.now());
    }

    public boolean isProximoAVencer() {
        if (!activo || fechaVencimiento == null || tipo == null) {
            return false;
        }

        LocalDate hoy = LocalDate.now();
        return !fechaVencimiento.isBefore(hoy)
                && !fechaVencimiento.isAfter(hoy.plusDays(tipo.getDiasAlertaProximoVencimiento()));
    }
}
