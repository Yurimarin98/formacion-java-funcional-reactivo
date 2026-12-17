package com.ias.seguros.cotizador.dominio.formatter;

import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.Error;
import com.ias.seguros.cotizador.dominio.validation.Ok;
import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;

import java.math.BigDecimal;
import java.util.stream.Collectors;

public final class ValidatedQuotationFormatter {

    private static final BigDecimal HIGH_PREMIUM_THRESHOLD = new BigDecimal("10000000.00");

    private ValidatedQuotationFormatter() {
    }

    public static String format(ValidationResult<ValidatedQuotation> result) {
        DomainRequire.notNull(result, "El resultado de validación es obligatorio");

        return switch (result) {
            case Ok<ValidatedQuotation>(var validatedQuotation)
                    when validatedQuotation.quotation().totalPremium().compareTo(HIGH_PREMIUM_THRESHOLD) > 0
                    && validatedQuotation.nonBlockingFailures().isEmpty() ->
                    "Cotización aprobada con revisión de suscripción. Prima total: %s".formatted(
                            validatedQuotation.quotation().totalPremium()
                    );

            case Ok<ValidatedQuotation>(var validatedQuotation)
                    when validatedQuotation.quotation().totalPremium().compareTo(HIGH_PREMIUM_THRESHOLD) > 0
                    && !validatedQuotation.nonBlockingFailures().isEmpty() ->
                    "Cotización aprobada con revisión de suscripción. Prima total: %s. Anotaciones: %s".formatted(
                            validatedQuotation.quotation().totalPremium(),
                            validatedQuotation.nonBlockingFailures().stream()
                                    .map(ValidationFailure::code)
                                    .collect(Collectors.joining(", "))
                    );

            case Ok<ValidatedQuotation>(var validatedQuotation) ->
                    "Cotización aprobada automáticamente. Prima total: %s".formatted(
                            validatedQuotation.quotation().totalPremium()
                    );

            case Error<ValidatedQuotation>(var failures)
                    when failures.size() == 1 -> "Cotización rechazada: %s".formatted(failures.getFirst().message());

            case Error<ValidatedQuotation>(var failures) -> "Cotización rechazada por %d motivos: %s".formatted(
                    failures.size(),
                    failures.stream()
                            .map(ValidationFailure::code)
                            .collect(Collectors.joining(", "))
            );
        };
    }
}