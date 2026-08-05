package com.sitra.sitra.service.exception;

import java.util.Map;

public class ChequeValidationException extends RuntimeException {

    private final Map<String, String> errores; // clave: nombre del campo, valor: mensaje

    public ChequeValidationException(Map<String, String> errores) {
        super("Error de validación en el cheque");
        this.errores = errores;
    }

    public Map<String, String> getErrores() {
        return errores;
    }
}
