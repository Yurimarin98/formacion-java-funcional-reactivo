package com.ias.seguros.cotizador.dominio;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.report.BatchReport;
import com.ias.seguros.cotizador.dominio.report.PremiumRange;
import com.ias.seguros.cotizador.dominio.report.QuotationBatchAnalytics;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;
import com.ias.seguros.cotizador.dominio.validation.quotation.QuotationSummary;
import com.ias.seguros.cotizador.dominio.validation.quotation.QuotationSummaryFormatter;
import com.ias.seguros.cotizador.dominio.validation.quotation.QuotationValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class QuotationEngine {

    private QuotationEngine() {
    }

    public static ValidationResult<Quotation> quotation(Quotation initialQuotation, LocalDate evaluationDate) {
        DomainRequire.notNull(initialQuotation, "La cotización inicial es obligatoria");
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        return QuotationValidator
                .validate(initialQuotation, evaluationDate)
                .map(SurchargeRuleEngine.composeEngine(evaluationDate));
    }

    public static QuotationSummary quotationAndDescribe(Quotation initialQuotation, LocalDate evaluationDate) {
        return QuotationSummaryFormatter.quotationAndDescribe(initialQuotation, evaluationDate);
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
}

