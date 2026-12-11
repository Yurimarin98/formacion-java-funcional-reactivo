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
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotationEngineTest {
    private static final LocalDate REFERENCE_DATE = LocalDate.of(2026, 12, 4);
    private static final BigDecimal BASE_RATE = SurchargeRuleEngine.DEFAULT_BASE_RATE;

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
    void shouldQuoteValidApplication() {
        CoverageType coverageType = CoverageType.TODO_RIESGO;
        Customer customer = new Customer(
                "123456789",
                "Ana Gómez",
                LocalDate.of(1990, 5, 10)
        );
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Mazda",
                Line.AUTOMOVILES,
                2022,
                new BigDecimal("100000000"),
                UsageType.PARTICULAR
        );
        BigDecimal expectedBasePremium = vehicle.comercialValue().multiply(BASE_RATE).setScale(2, RoundingMode.HALF_UP);
        ValidationResult<Quotation> result = QuotationEngine.quotation(customer, vehicle, coverageType, BASE_RATE, REFERENCE_DATE);

        if (result instanceof Ok<Quotation>(Quotation q)) {
            assertTrue(q.basePremium().compareTo(expectedBasePremium) == 0);
            assertTrue(q.totalPremium().compareTo(expectedBasePremium) > 0);
        }
    }

    @Test
    void shouldRejectInvalidApplicationWithoutCalculatingSurcharges() {
        CoverageType coverageType = CoverageType.TERCEROS_BASICO;
        Customer customer = new Customer(
                "123456789",
                "Ana Gómez",
                LocalDate.of(2012, 5, 10)
        );
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Mazda",
                Line.AUTOMOVILES,
                1985,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR
        );

        ValidationResult<Quotation> result = QuotationEngine.quotation(customer, vehicle, coverageType, BASE_RATE, REFERENCE_DATE);

        if (result instanceof Error<Quotation>(var failures)) {
            assertEquals(2, failures.size());
        }
    }

    @Test
    void shouldReturnEvaluatedQuotationAndApprovedDescriptionWhenValid() {
        CoverageType coverageType = CoverageType.TERCEROS_BASICO;
        Customer customer = new Customer(
                "123456789",
                "Ana Gómez",
                LocalDate.of(1990, 5, 10)
        );
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Mazda",
                Line.AUTOMOVILES,
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR
        );

        QuotationSummary summary = QuotationEngine.quotationAndDescribe(customer, vehicle, coverageType, BASE_RATE, REFERENCE_DATE);

        assertTrue(summary.describe().startsWith("Cotización aprobada automáticamente."));
        assertTrue(summary.quotation().totalPremium().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldReturnHighPremiumDescriptionWhenExceedingThreshold() {
        CoverageType coverageType = CoverageType.TODO_RIESGO;
        Customer customer = new Customer(
                "123456789",
                "Ana Gómez",
                LocalDate.of(1990, 5, 10)
        );
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Mazda",
                Line.AUTOMOVILES,
                2022,
                new BigDecimal("400000000"),
                UsageType.PARTICULAR
        );

        QuotationSummary summary = QuotationEngine.quotationAndDescribe(customer, vehicle, coverageType, BASE_RATE, REFERENCE_DATE);

        assertTrue(summary.describe().startsWith("Cotización aprobada con revisión de suscripción."));
        assertTrue(summary.quotation().totalPremium().compareTo(new BigDecimal("10000000.00")) > 0);
    }

    @Test
    void shouldReturnInitialQuotationAndSingleRejectionMessageWhenOneRuleFails() {
        CoverageType coverageType = CoverageType.TERCEROS_BASICO;
        Customer customer = new Customer(
                "123456789",
                "Ana Gómez",
                LocalDate.of(2012, 5, 10)
        );
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Mazda",
                Line.AUTOMOVILES,
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR
        );

        QuotationSummary summary = QuotationEngine.quotationAndDescribe(customer, vehicle, coverageType, BASE_RATE, REFERENCE_DATE);

        assertNotNull(summary.quotation());
        assertEquals("Cotización rechazada: El conductor debe tener al menos 18 años", summary.describe());
    }

    @Test
    void shouldReturnInitialQuotationAndMultipleRejectionCodesWhenSeveralRulesFail() {
        CoverageType coverageType = CoverageType.TODO_RIESGO;
        Customer customer = new Customer(
                "123456789",
                "Ana Gómez",
                LocalDate.of(2012, 5, 10)
        );
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Mazda",
                Line.AUTOMOVILES,
                1985,
                new BigDecimal("600000000"),
                UsageType.PARTICULAR
        );

        QuotationSummary summary = QuotationEngine.quotationAndDescribe(customer, vehicle, coverageType, BASE_RATE, REFERENCE_DATE);

        assertNotNull(summary.quotation());
        assertTrue(summary.describe().startsWith("Cotización rechazada por 4 motivos:"));
        assertTrue(summary.describe().contains("CONDUCTOR_MENOR_EDAD"));
        assertTrue(summary.describe().contains("MODELO_VEHICULO_NO_ASEGURABLE"));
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

    @Test
    void shouldThrowExceptionWhenArgumentsAreNull() {
        CoverageType coverageType = CoverageType.TERCEROS_BASICO;
        Customer customer = new Customer(
                "123456789",
                "Ana Gómez",
                LocalDate.of(1990, 5, 10)
        );
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Mazda",
                Line.AUTOMOVILES,
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR
        );

        assertThrows(RuntimeException.class, () -> QuotationEngine.quotationAndDescribe(null, vehicle, coverageType, BASE_RATE, REFERENCE_DATE));
        assertThrows(RuntimeException.class, () -> QuotationEngine.quotationAndDescribe(customer, null, coverageType, BASE_RATE, REFERENCE_DATE));
        assertThrows(RuntimeException.class, () -> QuotationEngine.quotationAndDescribe(customer, vehicle, null, BASE_RATE, REFERENCE_DATE));
        assertThrows(RuntimeException.class, () -> QuotationEngine.quotationAndDescribe(customer, vehicle, coverageType, BASE_RATE, null));
    }
}