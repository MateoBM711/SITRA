package com.sitra.sitra.config;

import com.sitra.sitra.choferes.Chofer;
import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Convierte el valor del <select> del formulario de Camión (el id de Chofer,
 * como String) hacia y desde la entidad Chofer.
 *
 * Al ser un @Component que implementa Formatter, Spring Boot lo detecta
 * automáticamente y lo registra en el ConversionService por defecto.
 * No hace falta ningún WebMvcConfigurer adicional.
 */
@Component
public class ChoferFormatter implements Formatter<Chofer> {

    // String -> Chofer (se ejecuta al hacer POST /camiones/guardar)
    @Override
    public Chofer parse(String text, Locale locale) {
        if (text == null || text.isBlank()) {
            return null;
        }
        // El controlador resuelve este id filtrado por el usuario autenticado.
        Chofer chofer = new Chofer();
        chofer.setId(Long.valueOf(text));
        return chofer;
    }

    // Chofer -> String (se ejecuta al renderizar el <select>, para marcar
    // la opción actualmente seleccionada al editar un camión)
    @Override
    public String print(Chofer chofer, Locale locale) {
        return (chofer != null && chofer.getId() != null) ? chofer.getId().toString() : "";
    }
}
