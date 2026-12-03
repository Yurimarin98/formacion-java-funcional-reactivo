package com.ias.seguros.cotizador.dominio.validation.quotation;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotationSummaryFormatterTest {
    private static final LocalDate REFERENCE_DATE = LocalDate.of(2026, 12, 3);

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
    void shouldReturnEvaluatedQuotationAndApprovedDescriptionWhenValid() {
        var initialQuotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        QuotationSummary summary = QuotationSummaryFormatter.quotationAndDescribe(initialQuotation, REFERENCE_DATE);

        assertTrue(summary.describe().startsWith("Cotización aprobada automáticamente."));
        assertTrue(summary.quotation().totalPremium().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldReturnHighPremiumDescriptionWhenExceedingThreshold() {
        var initialQuotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("400000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        QuotationSummary summary = QuotationSummaryFormatter.quotationAndDescribe(initialQuotation, REFERENCE_DATE);

        assertTrue(summary.describe().startsWith("Cotización aprobada con revisión de suscripción."));
        assertTrue(summary.quotation().totalPremium().compareTo(new BigDecimal("10000000.00")) > 0);
    }

    @Test
    void shouldReturnInitialQuotationAndSingleRejectionMessageWhenOneRuleFails() {
        var initialQuotation = createQuotation(
                LocalDate.of(2012, 5, 10), // Conductor menor de edad
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        QuotationSummary summary = QuotationSummaryFormatter.quotationAndDescribe(initialQuotation, REFERENCE_DATE);

        assertEquals(initialQuotation, summary.quotation());
        assertEquals("Cotización rechazada: El conductor debe tener al menos 18 años", summary.describe());
    }

    @Test
    void shouldReturnInitialQuotationAndMultipleRejectionCodesWhenSeveralRulesFail() {
        var initialQuotation = createQuotation(
                LocalDate.of(2012, 5, 10), // Menor de edad
                1985,                      // Modelo menor a 1990 + >15 años todo riesgo
                new BigDecimal("600000000"), // Excede valor comercial
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        QuotationSummary summary = QuotationSummaryFormatter.quotationAndDescribe(initialQuotation, REFERENCE_DATE);

        assertEquals(initialQuotation, summary.quotation());
        assertTrue(summary.describe().startsWith("Cotización rechazada por 4 motivos:"));
        assertTrue(summary.describe().contains("CONDUCTOR_MENOR_EDAD"));
        assertTrue(summary.describe().contains("MODELO_VEHICULO_NO_ASEGURABLE"));
    }

    @Test
    void shouldFormatSingleFailureDirectly() {
        var singleError = ValidationResult.<Quotation>error(
                new ValidationFailure("CODIGO_PRUEBA", "Mensaje de rechazo único")
        );

        String formatted = QuotationSummaryFormatter.format(singleError);

        assertEquals("Cotización rechazada: Mensaje de rechazo único", formatted);
    }

    @Test
    void shouldFormatMultipleFailuresDirectly() {
        var multiError = ValidationResult.<Quotation>errors(List.of(
                new ValidationFailure("ERR_1", "Primer error"),
                new ValidationFailure("ERR_2", "Segundo error")
        ));

        String formatted = QuotationSummaryFormatter.format(multiError);

        assertEquals("Cotización rechazada por 2 motivos: ERR_1, ERR_2", formatted);
    }

    @Test
    void shouldThrowExceptionWhenArgumentsAreNull() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        assertThrows(RuntimeException.class, () -> QuotationSummaryFormatter.quotationAndDescribe(null, REFERENCE_DATE));
        assertThrows(RuntimeException.class, () -> QuotationSummaryFormatter.quotationAndDescribe(quotation, null));
        assertThrows(RuntimeException.class, () -> QuotationSummaryFormatter.format(null));
    }
}