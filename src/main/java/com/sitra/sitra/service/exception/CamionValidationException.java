package com.sitra.sitra.service.exception;

import java.util.HashMap;
import java.util.Map;

public class CamionValidationException extends RuntimeException {

    private final Map<String, String> errores = new HashMap<>();

    public CamionValidationException(String campo, String mensaje) {
        super(mensaje);
        this.errores.put(campo, mensaje);
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
