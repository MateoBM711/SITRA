package com.sitra.sitra.usuarios;

import java.util.Map;

public class UsuarioValidationException extends RuntimeException {
    private final Map<String, String> errores;

    public UsuarioValidationException(Map<String, String> errores) {
        this.errores = errores;
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
