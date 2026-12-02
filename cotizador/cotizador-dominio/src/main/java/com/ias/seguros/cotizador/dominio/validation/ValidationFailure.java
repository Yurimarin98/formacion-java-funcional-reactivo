package com.ias.seguros.cotizador.dominio.validation;

import com.ias.seguros.cotizador.dominio.util.DomainRequire;

public record ValidationFailure(String code, String message) {
    public ValidationFailure {
        code = DomainRequire.notBlank(code, "El código de error es obligatorio");
        message = DomainRequire.notBlank(message, "El mensaje de error es obligatorio");
    }
}
