package com.ias.seguros.cotizador.dominio;

import com.ias.seguros.cotizador.dominio.model.Quotation;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.report.BatchReport;
import com.ias.seguros.cotizador.dominio.report.PremiumRange;
import com.ias.seguros.cotizador.dominio.report.QuotationBatchAnalytics;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.Error;
import com.ias.seguros.cotizador.dominio.validation.Ok;
import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;
import com.ias.seguros.cotizador.dominio.formatter.ValidatedQuotationFormatter;
import com.ias.seguros.cotizador.dominio.validation.quotationrequest.QuotationRequestValidator;
import com.ias.seguros.cotizador.dominio.formatter.ValidatedQuotation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class QuotationEngine {

    private QuotationEngine() {
    }

    public static ValidationResult<ValidatedQuotation> quotation(QuotationRequest request, BigDecimal rate, LocalDate evaluationDate) {
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        return quotationValidationResult(request, evaluationDate)
                .flatMap(nonBlockingFailures -> {
                    Quotation quotationInitial = quotationInitial(request, rate, evaluationDate);
                    Quotation quotation = SurchargeRuleEngine.composeEngine(evaluationDate).apply(quotationInitial);
                    return ValidationResult.ok(new ValidatedQuotation(quotation, nonBlockingFailures));
                });
    }

    public static QuotationSummary quotationAndDescribe(QuotationRequest request, BigDecimal rate, LocalDate evaluationDate) {
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        Quotation initialQuotation = quotationInitial(request, rate, evaluationDate);

        ValidationResult<ValidatedQuotation> quotationResult = quotation(request, rate, evaluationDate);

        return switch (quotationResult) {
            case Ok<ValidatedQuotation>(var evaluatedQuotation) ->
                    new QuotationSummary(evaluatedQuotation.quotation(), ValidatedQuotationFormatter.format(quotationResult));

            case Error<ValidatedQuotation> ignored -> new QuotationSummary(initialQuotation, ValidatedQuotationFormatter.format(quotationResult));
        };
    }

    public static BatchReport processBatchReport(List<QuotationRequest> quotationRequests, LocalDate evaluationDate) {
        DomainRequire.notNull(quotationRequests, "La lista de cotizaciones es obligatoria");
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        BigDecimal rate = SurchargeRuleEngine.DEFAULT_BASE_RATE;

        List<ValidationResult<ValidatedQuotation>> results =
                QuotationBatchAnalytics.processBatchSequential(quotationRequests, rate, evaluationDate);

        Map<Boolean, List<ValidationResult<ValidatedQuotation>>> partitioned =
                QuotationBatchAnalytics.partitionByApproval(results);

        Map<CoverageType, BigDecimal> totalsByCoverage =
                QuotationBatchAnalytics.totalPremiumByCoverage(results);

        PremiumRange premiumRange =
                QuotationBatchAnalytics.calculatePremiumRange(results);

        return new BatchReport(
                results.size(),
                partitioned.get(true).size(),
                partitioned.get(false).size(),
                totalsByCoverage,
                premiumRange
        );
    }

    private static Quotation quotationInitial (QuotationRequest request, BigDecimal rate, LocalDate evaluationDate){
        DomainRequire.notNull(request, "La solicitud de cotización es obligatoria");

        BigDecimal baseRate = rate != null ? rate : SurchargeRuleEngine.DEFAULT_BASE_RATE;

        return Quotation.initial(request, baseRate, evaluationDate);
    }

    private static ValidationResult<List<ValidationFailure>> quotationValidationResult (QuotationRequest request, LocalDate evaluationDate){
        return QuotationRequestValidator
                .validate(request, evaluationDate);
    }
}

