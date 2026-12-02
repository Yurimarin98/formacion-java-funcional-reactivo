package com.ias.seguros.cotizador.dominio.validation;

import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public sealed interface ValidationResult<T> permits Ok, Error {

    static <T> ValidationResult<T> ok(T value) {
        return new Ok<>(value);
    }

    static <T> ValidationResult<T> error(ValidationFailure failure) {
        DomainRequire.notNull(failure, "El fallo es obligatorio");
        return new Error<>(List.of(failure));
    }

    static <T> ValidationResult<T> errors(List<ValidationFailure> failures) {
        return new Error<>(failures);
    }

    default <U> ValidationResult<U> map(Function<T, U> mapper) {
        DomainRequire.notNull(mapper, "La función de transformación es obligatoria");
        return switch (this) {
            case Ok<T>(var value) -> ok(mapper.apply(value));
            case Error<T>(var failures) -> errors(failures);
        };
    }

    default <U> ValidationResult<U> flatMap(Function<T, ValidationResult<U>> mapper) {
        DomainRequire.notNull(mapper, "La función de encadenamiento es obligatoria");
        return switch (this) {
            case Ok<T>(var value) -> mapper.apply(value);
            case Error<T>(var failures) -> errors(failures);
        };
    }

    default Optional<T> toOptional() {
        return switch (this) {
            case Ok<T>(var value) -> Optional.of(value);
            case Error<T> ignored -> Optional.empty();
        };
    }
}