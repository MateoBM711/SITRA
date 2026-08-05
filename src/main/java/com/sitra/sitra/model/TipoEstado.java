package com.sitra.sitra.model;

public enum TipoEstado {
    DISPONIBLE("Disponible"),
    ENTREGADO("Entregado"),
    DEPOSITADO("Depositado"),
    COBRADO("Cobrado"),
    ENDOSADO("Endosado"),
    ANULADO("Anulado"),
    VENCIDO("Vencido");

    private final String descripcion;

    TipoEstado(String descripcion){
        this.descripcion = descripcion;
    }

    public String getDescripcion(){
        return descripcion;
    }
}
