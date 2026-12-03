package com.ias.seguros.cotizador.dominio.report;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotationBatchAnalyticsTest {
    private static final LocalDate REFERENCE_DATE = LocalDate.of(2026, 12, 3);

    private Quotation createQuotation(LocalDate birthDate, BigDecimal commercialValue, CoverageType coverage) {
        var customer = new Customer("123456789", "Ana Gómez", birthDate);
        var vehicle = new Vehicle("ABC123", "Mazda", Line.AUTOMOVILES, 2022, commercialValue, UsageType.PARTICULAR);
        return Quotation.initial(customer, vehicle, coverage, SurchargeRuleEngine.DEFAULT_BASE_RATE, REFERENCE_DATE);
    }

    @Test
    void shouldPartitionApprovedAndRejectedQuotations() {
        var valid = createQuotation(LocalDate.of(1990, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);
        var underage = createQuotation(LocalDate.of(2012, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);

        var processed = QuotationBatchAnalytics.processBatchSequential(List.of(valid, underage), REFERENCE_DATE);
        var partitioned = QuotationBatchAnalytics.partitionByApproval(processed);

        assertEquals(1, partitioned.get(true).size());
        assertEquals(1, partitioned.get(false).size());
    }

    @Test
    void shouldGroupTotalPremiumByCoverageIgnoringRejectedOnes() {
        var q1 = createQuotation(LocalDate.of(1990, 5, 10), new BigDecimal("100000000"), CoverageType.TERCEROS_BASICO);
        var q2 = createQuotation(LocalDate.of(1990, 5, 10), new BigDecimal("100000000"), CoverageType.TERCEROS_BASICO);
        var rejected = createQuotation(LocalDate.of(2012, 5, 10), new BigDecimal("100000000"), CoverageType.TODO_RIESGO);

        var processed = QuotationBatchAnalytics.processBatchSequential(List.of(q1, q2, rejected), REFERENCE_DATE);
        var totalsByCoverage = QuotationBatchAnalytics.totalPremiumByCoverage(processed);

        assertEquals(1, totalsByCoverage.size());
        assertTrue(totalsByCoverage.containsKey(CoverageType.TERCEROS_BASICO));
        assertFalse(totalsByCoverage.containsKey(CoverageType.TODO_RIESGO));
    }

    @Test
    void shouldCalculateMinAndMaxPremiumWithTeeing() {
        var small = createQuotation(LocalDate.of(1990, 5, 10), new BigDecimal("50000000"), CoverageType.TERCEROS_BASICO);
        var large = createQuotation(LocalDate.of(1990, 5, 10), new BigDecimal("200000000"), CoverageType.TERCEROS_BASICO);

        var processed = QuotationBatchAnalytics.processBatchSequential(List.of(small, large), REFERENCE_DATE);
        var range = QuotationBatchAnalytics.calculatePremiumRange(processed);

        assertTrue(range.minTotalPremium().isPresent());
        assertTrue(range.maxTotalPremium().isPresent());
        assertTrue(range.maxTotalPremium().get().compareTo(range.minTotalPremium().get()) > 0);
    }

    @Test
    void shouldReturnEmptyRangeWhenNoQuotationsAreApproved() {
        var rejected = createQuotation(LocalDate.of(2012, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);

        var processed = QuotationBatchAnalytics.processBatchSequential(List.of(rejected), REFERENCE_DATE);
        var range = QuotationBatchAnalytics.calculatePremiumRange(processed);

        assertTrue(range.minTotalPremium().isEmpty());
        assertTrue(range.maxTotalPremium().isEmpty());
    }
}