package com.ias.seguros.cotizador.dominio.validation;

import com.ias.seguros.cotizador.dominio.util.DomainRequire;

public record Ok<T>(T value) implements ValidationResult<T>{
    public Ok {
        DomainRequire.notNull(value, "El valor exitoso es obligatorio");
    }
}
