package com.sitra.sitra.clientes;

public enum TipoResponsabilidadAfip {
    RESPONSABLE_INSCRIPTO("IVA Responsable Inscripto"),
    MONOTRIBUTO("Responsable Monotributo"),
    EXENTO("IVA Sujeto Exento"),
    CONSUMIDOR_FINAL("Consumidor Final"),
    NO_RESPONSABLE("No Responsable"),
    NO_CATEGORIZADO("Sujeto No Categorizado"),
    EXTERIOR("Cliente del Exterior"),
    LIBERADO("IVA Liberado – Ley Nº 19.640"),
    MONOTRIBUTO_SOCIAL("Monotributista Social"),
    NO_ALCANZADO("IVA No Alcanzado"),
    MONOTRIBUTO_TRABAJADOR("Monotributista Trabajador Independiente Promovido");

    private final String descripcion;

    TipoResponsabilidadAfip(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}