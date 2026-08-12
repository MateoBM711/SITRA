package com.sitra.sitra.choferes;

import com.sitra.sitra.camiones.Camion;
import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name= "choferes")
public class Chofer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false,unique = true, length = 10)
    private String dni;

    @OneToOne
    @JoinColumn(name = "camion_id")
    private Camion camion;

    private LocalDate vencimientoCarnet;
    private String telefono;
    private String domicilio;
    private boolean activo;

    public Chofer(){}

    public Chofer(String nombre, String dni, LocalDate vencimientoCarnet,String telefono, String domicilio) {
        this.nombre = nombre;
        this.dni = dni;
        this.vencimientoCarnet = vencimientoCarnet;
        this.telefono = telefono;
        this.domicilio = domicilio;
        this.activo = true;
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

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public LocalDate getVencimientoCarnet() {
        return vencimientoCarnet;
    }

    public void setVencimientoCarnet(LocalDate vencimientoCarnet) {
        this.vencimientoCarnet = vencimientoCarnet;
    }

    public boolean isCarnetProximoAVencer() {
        LocalDate hoy = LocalDate.now();
        return vencimientoCarnet != null
                && !vencimientoCarnet.isBefore(hoy)
                && vencimientoCarnet.isBefore(hoy.plusDays(30));
    }

    public boolean isCarnetVencido() {
        return vencimientoCarnet != null
                && vencimientoCarnet.isBefore(LocalDate.now());
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public boolean isActivo(){
        return activo;
    }
    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
