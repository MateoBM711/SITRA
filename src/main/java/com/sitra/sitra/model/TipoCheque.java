package com.sitra.sitra.model;

public enum TipoCheque {
    PROPIO("Propio"),
    TERCERO("Tercero");

    private final String descripcion;

    TipoCheque(String descripcion){
        this.descripcion = descripcion;
    }

    public String getDescripcion(){
        return descripcion;
    }
}
