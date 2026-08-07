package com.sitra.sitra.camiones;

public enum TipoDocumento {
    VTV("VTV", 30),
    SEGURO("Seguro", 7),
    PATENTE("Patente", 30);

    private final String descripcion;
    private final int diasAlertaProximoVencimiento;

    TipoDocumento(String descripcion, int diasAlertaProximoVencimiento) {
        this.descripcion = descripcion;
        this.diasAlertaProximoVencimiento = diasAlertaProximoVencimiento;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getDiasAlertaProximoVencimiento() {
        return diasAlertaProximoVencimiento;
    }
}
