package com.ias.seguros.cotizador.dominio;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.report.BatchReport;
import com.ias.seguros.cotizador.dominio.report.PremiumRange;
import com.ias.seguros.cotizador.dominio.report.QuotationBatchAnalytics;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.Error;
import com.ias.seguros.cotizador.dominio.validation.Ok;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;
import com.ias.seguros.cotizador.dominio.validation.quotation.QuotationSummaryFormatter;
import com.ias.seguros.cotizador.dominio.validation.quotation.QuotationValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class QuotationEngine {

    private QuotationEngine() {
    }

    public static ValidationResult<Quotation> quotation(Customer customer, Vehicle vehicle, CoverageType coverageType, BigDecimal rate, LocalDate evaluationDate) {
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        Quotation initialQuotation = quotationInitial(customer, vehicle, coverageType, rate, evaluationDate);

        return quotationValidationResult(initialQuotation, evaluationDate);
    }

    public static QuotationSummary quotationAndDescribe(Customer customer, Vehicle vehicle, CoverageType coverageType, BigDecimal rate, LocalDate evaluationDate) {
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        Quotation initialQuotation = quotationInitial(customer, vehicle, coverageType, rate, evaluationDate);

        ValidationResult<Quotation> quotationResult = quotationValidationResult(initialQuotation, evaluationDate);

        return switch (quotationResult) {
            case Ok<Quotation>(var evaluatedQuotation) ->
                    new QuotationSummary(evaluatedQuotation, QuotationSummaryFormatter.format(quotationResult));

            case Error<Quotation> ignored -> new QuotationSummary(initialQuotation, QuotationSummaryFormatter.format(quotationResult));
        };
    }

    public static BatchReport processBatchReport(List<Quotation> quotations, LocalDate evaluationDate) {
        DomainRequire.notNull(quotations, "La lista de cotizaciones es obligatoria");
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        List<ValidationResult<Quotation>> results =
                QuotationBatchAnalytics.processBatchSequential(quotations, evaluationDate);

        Map<Boolean, List<ValidationResult<Quotation>>> partitioned =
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

    private static Quotation quotationInitial (Customer customer, Vehicle vehicle, CoverageType coverageType, BigDecimal rate, LocalDate evaluationDate){
        DomainRequire.notNull(customer, "El cliente es obligatorio");
        DomainRequire.notNull(vehicle, "El vehículo es obligatorio");
        DomainRequire.notNull(coverageType, "La cobertura de la póliza es obligatoria");

        BigDecimal baseRate = rate != null ? rate : SurchargeRuleEngine.DEFAULT_BASE_RATE;

        return Quotation.initial(customer, vehicle, coverageType, baseRate, evaluationDate);
    }

    private static ValidationResult<Quotation> quotationValidationResult (Quotation initialQuotation, LocalDate evaluationDate){
        return QuotationValidator
                .validate(initialQuotation, evaluationDate)
                .map(SurchargeRuleEngine.composeEngine(evaluationDate));
    }
}

