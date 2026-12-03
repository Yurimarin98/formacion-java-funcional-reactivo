package com.ias.seguros.cotizador.dominio.validation.quotation;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.Error;
import com.ias.seguros.cotizador.dominio.validation.Ok;
import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Collectors;

public final class QuotationSummaryFormatter {

    private static final BigDecimal HIGH_PREMIUM_THRESHOLD = new BigDecimal("10000000.00");

    private QuotationSummaryFormatter() {
    }

    public static QuotationSummary quotationAndDescribe(Quotation initialQuotation, LocalDate evaluationDate) {
        DomainRequire.notNull(initialQuotation, "La cotización inicial es obligatoria");
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        ValidationResult<Quotation> evaluatedResult = QuotationValidator
                .validate(initialQuotation, evaluationDate)
                .map(SurchargeRuleEngine.composeEngine(evaluationDate));

        return switch (evaluatedResult) {
            case Ok<Quotation>(var evaluatedQuotation) ->
                    new QuotationSummary(evaluatedQuotation, format(evaluatedResult));

            case com.ias.seguros.cotizador.dominio.validation.Error<Quotation> ignored ->
                new QuotationSummary(initialQuotation, format(evaluatedResult));
        };
    }

    public static String format(ValidationResult<Quotation> result) {
        DomainRequire.notNull(result, "El resultado de validación es obligatorio");

        return switch (result) {
            case Ok<Quotation>(var q)
                    when q.totalPremium().compareTo(HIGH_PREMIUM_THRESHOLD) > 0 ->
                    "Cotización aprobada con revisión de suscripción. Prima total: %s".formatted(q.totalPremium());

            case Ok<Quotation>(var q) ->
                    "Cotización aprobada automáticamente. Prima total: %s".formatted(q.totalPremium());

            case com.ias.seguros.cotizador.dominio.validation.Error<Quotation>(var failures)
                    when failures.size() == 1 -> "Cotización rechazada: %s".formatted(failures.getFirst().message());

            case Error<Quotation>(var failures) -> "Cotización rechazada por %d motivos: %s".formatted(
                    failures.size(),
                    failures.stream()
                            .map(ValidationFailure::code)
                            .collect(Collectors.joining(", "))
            );
        };
    }
}