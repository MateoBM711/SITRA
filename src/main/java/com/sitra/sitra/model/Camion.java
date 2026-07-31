package com.sitra.sitra.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.sitra.sitra.util.PatenteCamion;

@Entity
@Table(name = "camiones")
public class Camion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(nullable = false, unique = true, length = 9)
    private String patente;

    @OneToOne
    @JoinColumn(name = "chofer_id")
    private Chofer chofer;

    @OneToMany(mappedBy = "camion", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Documento> documentos = new ArrayList<>();

    @Column(nullable = false)
    private boolean activo = true;

    public Camion() {}

    public Camion(String patente) {
        this.patente = patente;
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

    public String getPatente() {
        return PatenteCamion.formatear(patente);
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public Chofer getChofer() {
        return chofer;
    }

    public void setChofer(Chofer chofer) {
        this.chofer = chofer;
    }

    public List<Documento> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<Documento> documentos) {
        this.documentos = documentos;
    }

    public void addDocumento(Documento documento){
        documentos.add(documento);
    }

    public long getCantidadDocumentosVencidos() {
        LocalDate hoy = LocalDate.now();
        return documentos.stream()
                .filter(Documento::isActivo)
                .filter(documento -> documento.getFechaVencimiento() != null)
                .filter(documento -> documento.getFechaVencimiento().isBefore(hoy))
                .count();
    }

    public long getCantidadDocumentosProximosAVencer() {
        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusMonths(1);
        return documentos.stream()
                .filter(Documento::isActivo)
                .filter(documento -> documento.getFechaVencimiento() != null)
                .filter(documento -> !documento.getFechaVencimiento().isBefore(hoy))
                .filter(documento -> !documento.getFechaVencimiento().isAfter(limite))
                .count();
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
