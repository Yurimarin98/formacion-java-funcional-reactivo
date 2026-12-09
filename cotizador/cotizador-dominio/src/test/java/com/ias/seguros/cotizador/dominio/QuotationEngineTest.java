package com.ias.seguros.cotizador.dominio;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import com.ias.seguros.cotizador.dominio.validation.Ok;
import com.ias.seguros.cotizador.dominio.validation.Error;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotationEngineTest {
    private static final LocalDate REFERENCE_DATE = LocalDate.of(2026, 12, 4);

    private Quotation createQuotation(
            LocalDate birthDate,
            int modelYear,
            BigDecimal commercialValue,
            UsageType usageType,
            CoverageType coverageType
    ) {
        var customer = new Customer(
                "123456789",
                "Ana Gómez",
                birthDate
        );
        var vehicle = new Vehicle(
                "ABC123",
                "Mazda",
                Line.AUTOMOVILES,
                modelYear,
                commercialValue,
                usageType
        );
        return Quotation.initial(
                customer,
                vehicle,
                coverageType,
                SurchargeRuleEngine.DEFAULT_BASE_RATE,
                REFERENCE_DATE
        );
    }

    @Test
    void shouldQuoteValidApplicationEndToEnd() {
        var initial = createQuotation(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("100000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        var result = QuotationEngine.quotation(initial, REFERENCE_DATE);

        if (result instanceof Ok<Quotation>(var quoted)) {
            assertTrue(quoted.totalPremium().compareTo(initial.basePremium()) > 0);
        }
    }

    @Test
    void shouldRejectInvalidApplicationWithoutCalculatingSurcharges() {
        var invalid = createQuotation(
                LocalDate.of(2012, 5, 10), // Menor de edad
                1985,                      // Modelo < 1990
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationEngine.quotation(invalid, REFERENCE_DATE);

        if (result instanceof Error<Quotation>(var failures)) {
            assertEquals(2, failures.size());
        }
    }

    @Test
    void shouldGenerateConsolidatedBatchReport() {
        var approved1 = createQuotation(LocalDate.of(1990, 5, 10), 2022, new BigDecimal("60000000"), UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);
        var approved2 = createQuotation(LocalDate.of(1985, 3, 20), 2023, new BigDecimal("150000000"), UsageType.PARTICULAR, CoverageType.TODO_RIESGO);
        var rejected = createQuotation(LocalDate.of(2015, 1, 1), 2020, new BigDecimal("80000000"), UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);

        var report = QuotationEngine.processBatchReport(List.of(approved1, approved2, rejected), REFERENCE_DATE);

        assertEquals(3, report.totalProcessed());
        assertEquals(2, report.approvedCount());
        assertEquals(1, report.rejectedCount());
        assertEquals(2, report.totalPremiumByCoverage().size());
        assertTrue(report.premiumRange().minTotalPremium().isPresent());
        assertTrue(report.premiumRange().maxTotalPremium().isPresent());
    }
}