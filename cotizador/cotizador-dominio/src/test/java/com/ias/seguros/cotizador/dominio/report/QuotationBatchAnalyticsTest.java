package com.ias.seguros.cotizador.dominio.report;

import com.ias.seguros.cotizador.dominio.model.Customer;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.Vehicle;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotationBatchAnalyticsTest {
    private static final LocalDate EVAL_DATE = LocalDate.of(2026, 12, 3);
    private static final BigDecimal BASE_RATE = SurchargeRuleEngine.DEFAULT_BASE_RATE;

    private QuotationRequest buildQuotationRequest(LocalDate birthDate, BigDecimal commercialValue, CoverageType coverage) {
        var customer = new Customer("123456789", "Ana Gómez", birthDate);
        var vehicle = new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2022, commercialValue, UsageType.PARTICULAR);
        return new QuotationRequest(customer, vehicle, coverage);
    }

    @Test
    void shouldPartitionApprovedAndRejectedQuotations() {
        var valid = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);
        var underage = buildQuotationRequest(LocalDate.of(2012, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);

        var processed = QuotationBatchAnalytics.processBatchSequential(List.of(valid, underage), BASE_RATE, EVAL_DATE);
        var partitioned = QuotationBatchAnalytics.partitionByApproval(processed);

        assertEquals(1, partitioned.get(true).size());
        assertEquals(1, partitioned.get(false).size());
    }

    @Test
    void shouldGroupTotalPremiumByCoverageIgnoringRejectedOnes() {
        var q1 = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("100000000"), CoverageType.TERCEROS_BASICO);
        var q2 = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("100000000"), CoverageType.TERCEROS_BASICO);
        var rejected = buildQuotationRequest(LocalDate.of(2012, 5, 10), new BigDecimal("100000000"), CoverageType.TODO_RIESGO);

        var processed = QuotationBatchAnalytics.processBatchSequential(List.of(q1, q2, rejected), BASE_RATE, EVAL_DATE);
        var totalsByCoverage = QuotationBatchAnalytics.totalPremiumByCoverage(processed);

        assertEquals(1, totalsByCoverage.size());
        assertTrue(totalsByCoverage.containsKey(CoverageType.TERCEROS_BASICO));
        assertFalse(totalsByCoverage.containsKey(CoverageType.TODO_RIESGO));
    }

    @Test
    void shouldCalculateMinAndMaxPremiumWithTeeing() {
        var small = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("50000000"), CoverageType.TERCEROS_BASICO);
        var large = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("200000000"), CoverageType.TERCEROS_BASICO);

        var processed = QuotationBatchAnalytics.processBatchSequential(List.of(small, large), BASE_RATE, EVAL_DATE);
        var range = QuotationBatchAnalytics.calculatePremiumRange(processed);

        assertTrue(range.minTotalPremium().isPresent());
        assertTrue(range.maxTotalPremium().isPresent());
        assertTrue(range.maxTotalPremium().get().compareTo(range.minTotalPremium().get()) > 0);
    }

    @Test
    void shouldReturnEmptyRangeWhenNoQuotationsAreApproved() {
        var rejected = buildQuotationRequest(LocalDate.of(2012, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);

        var processed = QuotationBatchAnalytics.processBatchSequential(List.of(rejected), BASE_RATE, EVAL_DATE);
        var range = QuotationBatchAnalytics.calculatePremiumRange(processed);

        assertTrue(range.minTotalPremium().isEmpty());
        assertTrue(range.maxTotalPremium().isEmpty());
    }
}