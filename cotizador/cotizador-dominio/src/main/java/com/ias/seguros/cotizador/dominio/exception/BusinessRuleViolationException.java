package com.ias.seguros.cotizador.dominio.exception;

public final class BusinessRuleViolationException extends DomainException {
    public BusinessRuleViolationException(String message) {
        super("ERR_BUSINESS_RULE", message);
    }
}
