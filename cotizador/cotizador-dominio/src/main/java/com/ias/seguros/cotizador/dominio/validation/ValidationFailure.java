package com.ias.seguros.cotizador.dominio.validation;

import com.ias.seguros.cotizador.dominio.util.DomainRequire;

public record ValidationFailure(String code, String message) {
    public ValidationFailure {
        code = DomainRequire.trimOrNull(code);
        message = DomainRequire.trimOrNull(message);
    }
}
