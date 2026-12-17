package com.ias.seguros.cotizador.dominio.formatter;

import com.ias.seguros.cotizador.dominio.model.Quotation;
import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;

import java.util.List;

public record ValidatedQuotation(
        Quotation quotation,
        List<ValidationFailure> nonBlockingFailures
) {
    public ValidatedQuotation {
        nonBlockingFailures = List.copyOf(nonBlockingFailures);
    }
}