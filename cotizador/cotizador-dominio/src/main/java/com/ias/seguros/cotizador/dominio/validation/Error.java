package com.ias.seguros.cotizador.dominio.validation;

import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.util.List;

public record Error<T>(List<ValidationFailure> failures) implements ValidationResult<T>{
    public Error {
        DomainRequire.notNull(failures, "La lista de errores es obligatoria");
        if (failures.isEmpty()) {
            throw new IllegalArgumentException("Debe existir al menos un error de validación");
        }

        failures = List.copyOf(failures);
    }
}
