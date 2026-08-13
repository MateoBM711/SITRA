package com.sitra.sitra.camiones.util;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Utilidades para representar las patentes de camiones en un formato uniforme. */
public final class PatenteCamion {
    private static final Pattern FORMATO_ANTERIOR = Pattern.compile("^([A-Z]{3})([0-9]{3})$");
    private static final Pattern FORMATO_MERCOSUR = Pattern.compile("^([A-Z]{2})([0-9]{3})([A-Z]{2})$");

    private PatenteCamion() {
    }

    public static String formatear(String patente) {
        if (patente == null) {
            return null;
        }

        String sinSeparadores = patente.replaceAll("[^a-zA-Z0-9]", "").toUpperCase(Locale.ROOT);
        Matcher anterior = FORMATO_ANTERIOR.matcher(sinSeparadores);
        if (anterior.matches()) {
            return anterior.group(1) + "-" + anterior.group(2);
        }

        Matcher mercosur = FORMATO_MERCOSUR.matcher(sinSeparadores);
        if (mercosur.matches()) {
            return mercosur.group(1) + "-" + mercosur.group(2) + "-" + mercosur.group(3);
        }

        return patente.trim().toUpperCase(Locale.ROOT);
    }

    public static boolean esValida(String patente) {
        String formateada = formatear(patente);
        return formateada != null
                && (formateada.matches("[A-Z]{3}-[0-9]{3}")
                || formateada.matches("[A-Z]{2}-[0-9]{3}-[A-Z]{2}"));
    }
}
