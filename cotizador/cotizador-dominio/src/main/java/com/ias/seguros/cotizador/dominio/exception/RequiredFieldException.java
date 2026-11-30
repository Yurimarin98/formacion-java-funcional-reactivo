package com.ias.seguros.cotizador.dominio.exception;

public final class RequiredFieldException extends DomainException {
    public RequiredFieldException(String message) {
        super("ERR_REQUIRED_FIELD", message);
    }
}
