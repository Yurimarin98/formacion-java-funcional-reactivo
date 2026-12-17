package com.ias.seguros.cotizador.dominio.validation;

import java.util.List;

public record Error<T>(List<ValidationFailure> failures) implements ValidationResult<T> {
    public Error {
        failures = failures == null ? List.of() : List.copyOf(failures);
    }
}
