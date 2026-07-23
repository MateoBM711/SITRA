package com.sitra.sitra.service.exception;

import java.util.Map;

public class ClienteValidationException extends RuntimeException{

    private final Map<String, String> errores; // clave: nombre del campo, valor: mensaje

    public ClienteValidationException(Map<String, String> errores) {
        super("Errores de validación en el cliente");
        this.errores = errores;
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
