package com.sitra.sitra.model;

public enum TipoDocumento {
    VTV("VTV"),
    SEGURO("Seguro"),
    PATENTE("Patente");

    private final String descripcion;

    TipoDocumento(String descripcion){ this.descripcion = descripcion; }

    public String getDescripcion() {
        return descripcion;
    }
}
