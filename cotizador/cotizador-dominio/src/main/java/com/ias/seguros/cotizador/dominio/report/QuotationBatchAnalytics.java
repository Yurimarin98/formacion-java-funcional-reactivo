package com.ias.seguros.cotizador.dominio.report;

import com.ias.seguros.cotizador.dominio.QuotationEngine;
import com.ias.seguros.cotizador.dominio.formatter.ValidatedQuotation;
import com.ias.seguros.cotizador.dominio.model.Quotation;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.Ok;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class QuotationBatchAnalytics {

    private QuotationBatchAnalytics() {
    }

    public static List<ValidationResult<ValidatedQuotation>> processBatchSequential(
            List<QuotationRequest> quotationRequests,
            BigDecimal rate,
            LocalDate evaluationDate
    ) {
        DomainRequire.notNull(quotationRequests, "La lista de cotizaciones es obligatoria");
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        return quotationRequests.stream()
                .map(request -> QuotationEngine.quotation(request, rate, evaluationDate))
                .toList();
    }

    public static List<ValidationResult<ValidatedQuotation>> processBatchParallel(
            List<QuotationRequest> quotations,
            BigDecimal rate,
            LocalDate evaluationDate
    ) {
        DomainRequire.notNull(quotations, "La lista de cotizaciones es obligatoria");
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        return quotations.parallelStream()
                .map(request -> QuotationEngine.quotation(request, rate, evaluationDate))
                .toList();
    }

    public static Map<CoverageType, BigDecimal> totalPremiumByCoverage(List<ValidationResult<ValidatedQuotation>> results) {
        DomainRequire.notNull(results, "Los resultados son obligatorios");

        return results.stream()
                .map(ValidationResult::toOptional)
                .flatMap(Optional::stream)
                .map(ValidatedQuotation::quotation)
                .collect(Collectors.groupingBy(
                        Quotation::coverageType,
                        QuotationCollectors.summingMoney(Quotation::totalPremium)
                ));
    }

    public static Map<Boolean, List<ValidationResult<ValidatedQuotation>>> partitionByApproval(
            List<ValidationResult<ValidatedQuotation>> results
    ) {
        DomainRequire.notNull(results, "Los resultados son obligatorios");

        return results.stream()
                .collect(Collectors.partitioningBy(r -> r instanceof Ok<ValidatedQuotation>));
    }

    public static PremiumRange calculatePremiumRange(List<ValidationResult<ValidatedQuotation>> results) {
        DomainRequire.notNull(results, "Los resultados son obligatorios");

        return results.stream()
                .map(ValidationResult::toOptional)
                .flatMap(Optional::stream)
                .map(ValidatedQuotation::quotation)
                .map(Quotation::totalPremium)
                .collect(Collectors.teeing(
                        Collectors.minBy(Comparator.naturalOrder()),
                        Collectors.maxBy(Comparator.naturalOrder()),
                        PremiumRange::new
                ));
    }
}