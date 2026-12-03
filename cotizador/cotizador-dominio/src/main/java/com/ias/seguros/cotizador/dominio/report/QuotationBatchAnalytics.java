package com.ias.seguros.cotizador.dominio.report;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.Ok;
import com.ias.seguros.cotizador.dominio.validation.quotation.QuotationValidator;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class QuotationBatchAnalytics {

    private QuotationBatchAnalytics() {
    }

    public static List<ValidationResult<Quotation>> processBatchSequential(
            List<Quotation> quotations,
            LocalDate evaluationDate
    ) {
        DomainRequire.notNull(quotations, "La lista de cotizaciones es obligatoria");
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        Function<Quotation, Quotation> engine = SurchargeRuleEngine.composeEngine(evaluationDate);

        return quotations.stream()
                .map(q -> QuotationValidator.validate(q, evaluationDate).map(engine))
                .toList();
    }

    public static List<ValidationResult<Quotation>> processBatchParallel(
            List<Quotation> quotations,
            LocalDate evaluationDate
    ) {
        DomainRequire.notNull(quotations, "La lista de cotizaciones es obligatoria");
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        Function<Quotation, Quotation> engine = SurchargeRuleEngine.composeEngine(evaluationDate);

        return quotations.parallelStream()
                .map(q -> QuotationValidator.validate(q, evaluationDate).map(engine))
                .toList();
    }

    public static Map<CoverageType, BigDecimal> totalPremiumByCoverage(List<ValidationResult<Quotation>> results) {
        DomainRequire.notNull(results, "Los resultados son obligatorios");

        return results.stream()
                .map(ValidationResult::toOptional)
                .flatMap(Optional::stream)
                .collect(Collectors.groupingBy(
                        Quotation::coverageType,
                        QuotationCollectors.summingMoney(Quotation::totalPremium)
                ));
    }

    public static Map<Boolean, List<ValidationResult<Quotation>>> partitionByApproval(
            List<ValidationResult<Quotation>> results
    ) {
        DomainRequire.notNull(results, "Los resultados son obligatorios");

        return results.stream()
                .collect(Collectors.partitioningBy(r -> r instanceof Ok<Quotation>));
    }

    public static PremiumRange calculatePremiumRange(List<ValidationResult<Quotation>> results) {
        DomainRequire.notNull(results, "Los resultados son obligatorios");

        return results.stream()
                .map(ValidationResult::toOptional)
                .flatMap(Optional::stream)
                .map(Quotation::totalPremium)
                .collect(Collectors.teeing(
                        Collectors.minBy(Comparator.naturalOrder()),
                        Collectors.maxBy(Comparator.naturalOrder()),
                        PremiumRange::new
                ));
    }
}