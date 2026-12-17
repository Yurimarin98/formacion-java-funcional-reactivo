package com.ias.seguros.cotizador.dominio;

import com.ias.seguros.cotizador.dominio.formatter.ValidatedQuotation;
import com.ias.seguros.cotizador.dominio.model.Customer;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.Vehicle;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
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
    private static final LocalDate EVAL_DATE = LocalDate.of(2026, 12, 4);
    private static final BigDecimal BASE_RATE = SurchargeRuleEngine.DEFAULT_BASE_RATE;

    private QuotationRequest buildQuotationRequest(
            LocalDate birthDate,
            int modelYear,
            BigDecimal commercialValue,
            CoverageType coverage
    ) {
        var customer = new Customer("123456789", "Ana Gómez", birthDate);
        var vehicle = new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, modelYear, commercialValue, UsageType.PARTICULAR);
        return new QuotationRequest(customer, vehicle, coverage);
    }

    @Test
    void shouldQuoteValidApplication() {
        QuotationRequest request = new QuotationRequest(
                new Customer(
                        "123456789",
                        "Ana Gómez",
                        LocalDate.of(1990, 5, 10)
                ),
                new Vehicle(
                        "ABC123",
                        "Mazda",
                        LineType.AUTOMOVILES,
                        2022,
                        new BigDecimal("100000000"),
                        UsageType.PARTICULAR
                ),
                CoverageType.TODO_RIESGO
        );

        BigDecimal expectedBasePremium = request.vehicle().comercialValue().multiply(BASE_RATE).setScale(2, RoundingMode.HALF_UP);
        ValidationResult<ValidatedQuotation> result = QuotationEngine.quotation(request, BASE_RATE, EVAL_DATE);

        if (result instanceof Ok<ValidatedQuotation>(ValidatedQuotation r)) {
            assertEquals(0, r.quotation().basePremium().compareTo(expectedBasePremium));
            assertTrue(r.quotation().totalPremium().compareTo(expectedBasePremium) > 0);
        }
    }

    @Test
    void shouldRejectInvalidApplicationWithoutCalculatingSurcharges() {
        QuotationRequest request = new QuotationRequest(
                new Customer(
                        "123456789",
                        "Ana Gómez",
                        LocalDate.of(2012, 5, 10)
                ),
                new Vehicle(
                        "ABC123",
                        "Mazda",
                        LineType.AUTOMOVILES,
                        1985,
                        new BigDecimal("80000000"),
                        UsageType.PARTICULAR
                ),
                CoverageType.TERCEROS_BASICO
        );

        ValidationResult<ValidatedQuotation> result = QuotationEngine.quotation(request, BASE_RATE, EVAL_DATE);

        if (result instanceof Error<ValidatedQuotation>(var failures)) {
            assertEquals(2, failures.size());
        }
    }

    @Test
    void shouldReturnEvaluatedQuotationAndApprovedDescriptionWhenValid() {
        QuotationRequest request = new QuotationRequest(
                new Customer(
                        "123456789",
                        "Ana Gómez",
                        LocalDate.of(1990, 5, 10)
                ),
                new Vehicle(
                        "ABC123",
                        "Mazda",
                        LineType.AUTOMOVILES,
                        2022,
                        new BigDecimal("80000000"),
                        UsageType.PARTICULAR
                ),
                CoverageType.TERCEROS_BASICO
        );

        QuotationSummary summary = QuotationEngine.quotationAndDescribe(request, BASE_RATE, EVAL_DATE);

        assertTrue(summary.describe().startsWith("Cotización aprobada automáticamente."));
        assertTrue(summary.quotation().totalPremium().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldReturnHighPremiumDescriptionWhenExceedingThreshold() {
        QuotationRequest request = new QuotationRequest(
                new Customer(
                        "123456789",
                        "Ana Gómez",
                        LocalDate.of(1990, 5, 10)
                ),
                new Vehicle(
                        "ABC123",
                        "Mazda",
                        LineType.AUTOMOVILES,
                        2022,
                        new BigDecimal("400000000"),
                        UsageType.PARTICULAR
                ),
                CoverageType.TODO_RIESGO
        );
        QuotationSummary summary = QuotationEngine.quotationAndDescribe(request, BASE_RATE, EVAL_DATE);

        assertTrue(summary.describe().startsWith("Cotización aprobada con revisión de suscripción."));
        assertTrue(summary.quotation().totalPremium().compareTo(new BigDecimal("10000000.00")) > 0);
    }

    @Test
    void shouldReturnInitialQuotationAndSingleRejectionMessageWhenOneRuleFails() {
        QuotationRequest request = new QuotationRequest(
                new Customer(
                        "123456789",
                        "Ana Gómez",
                        LocalDate.of(2012, 5, 10)
                ),
                new Vehicle(
                        "ABC123",
                        "Mazda",
                        LineType.AUTOMOVILES,
                        2022,
                        new BigDecimal("80000000"),
                        UsageType.PARTICULAR
                ),
                CoverageType.TERCEROS_BASICO
        );

        QuotationSummary summary = QuotationEngine.quotationAndDescribe(request, BASE_RATE, EVAL_DATE);

        assertNotNull(summary.quotation());
        assertEquals("Cotización rechazada: El conductor debe tener al menos 18 años", summary.describe());
    }

    @Test
    void shouldReturnInitialQuotationAndMultipleRejectionCodesWhenSeveralRulesFail() {
        QuotationRequest request = new QuotationRequest(
                new Customer(
                        "123456789",
                        "Ana Gómez",
                        LocalDate.of(2012, 5, 10)
                ),
                new Vehicle(
                        "ABC123",
                        "Mazda",
                        LineType.AUTOMOVILES,
                        1985,
                        new BigDecimal("600000000"),
                        UsageType.PARTICULAR
                ),
                CoverageType.TODO_RIESGO
        );

        QuotationSummary summary = QuotationEngine.quotationAndDescribe(request, BASE_RATE, EVAL_DATE);

        assertNotNull(summary.quotation());
        assertTrue(summary.describe().startsWith("Cotización rechazada por 4 motivos:"));
        assertTrue(summary.describe().contains("CONDUCTOR_MENOR_EDAD"));
        assertTrue(summary.describe().contains("MODELO_VEHICULO_NO_ASEGURABLE"));
    }

    @Test
    void shouldGenerateConsolidatedBatchReport() {
        var approved1 = buildQuotationRequest(LocalDate.of(1990, 5, 10), 2022, new BigDecimal("60000000"), CoverageType.TERCEROS_BASICO);
        var approved2 = buildQuotationRequest(LocalDate.of(1985, 3, 20), 2023, new BigDecimal("150000000"), CoverageType.TODO_RIESGO);
        var rejected = buildQuotationRequest(LocalDate.of(2015, 1, 1), 2020, new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);

        var report = QuotationEngine.processBatchReport(List.of(approved1, approved2, rejected), EVAL_DATE);

        assertEquals(3, report.totalProcessed());
        assertEquals(2, report.approvedCount());
        assertEquals(1, report.rejectedCount());
        assertEquals(2, report.totalPremiumByCoverage().size());
        assertTrue(report.premiumRange().minTotalPremium().isPresent());
        assertTrue(report.premiumRange().maxTotalPremium().isPresent());
    }

    @Test
    void shouldThrowExceptionWhenArgumentsAreNull() {
        QuotationRequest request = new QuotationRequest(
                new Customer(
                        "123456789",
                        "Ana Gómez",
                        LocalDate.of(2012, 5, 10)
                ),
                new Vehicle(
                        "ABC123",
                        "Mazda",
                        LineType.AUTOMOVILES,
                        1985,
                        new BigDecimal("600000000"),
                        UsageType.PARTICULAR
                ),
                CoverageType.TERCEROS_BASICO
        );

        assertThrows(RuntimeException.class, () -> QuotationEngine.quotationAndDescribe( null, BASE_RATE, EVAL_DATE));
        assertThrows(RuntimeException.class, () -> QuotationEngine.quotationAndDescribe(request, BASE_RATE, null));
    }
}