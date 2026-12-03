package com.ias.seguros.cotizador.dominio.validation.quotation;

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

import static org.junit.jupiter.api.Assertions.*;

class QuotationValidatorTest {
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
    void shouldReturnOkWhenAllRulesPass() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        var ok = assertInstanceOf(Ok.class, result);
        assertEquals(quotation, ok.value());
    }

    @Test
    void shouldReturnErrorWhenDriverIsUnder18() {
        var quotation = createQuotation(
                LocalDate.of(2010, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("CONDUCTOR_MENOR_EDAD", error.failures().getFirst().code());
    }

    @Test
    void shouldAcceptDriverExactly18YearsOld() {
        var quotation = createQuotation(
                REFERENCE_DATE.minusYears(18),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        assertInstanceOf(Ok.class, result);
    }

    @Test
    void shouldReturnErrorWhenVehicleModelYearIsBefore1990() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                1989,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("MODELO_VEHICULO_NO_ASEGURABLE", error.failures().getFirst().code());
    }

    @Test
    void shouldAcceptVehicleModelYearEqualTo1990() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                1990,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        assertInstanceOf(Ok.class, result);
    }

    @Test
    void shouldReturnErrorWhenVehicleIsTooOldForFullCoverage() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2010,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("VEHICULO_ANTIGUO_TODO_RIESGO", error.failures().getFirst().code());
    }

    @Test
    void shouldAcceptFullCoverageWhenVehicleIsExactly15YearsOld() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2011,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        assertInstanceOf(Ok.class, result);
    }

    @Test
    void shouldReturnErrorWhenCommercialValueExceedsLimit() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("500000001"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("VALOR_COMERCIAL_EXCEDIDO", error.failures().getFirst().code());
    }

    @Test
    void shouldAcceptCommercialValueEqualToMaxLimit() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("500000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        assertInstanceOf(Ok.class, result);
    }

    @Test
    void shouldReturnErrorWhenCommercialVehicleHasThirdPartyCoverage() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.COMERCIAL,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("USO_COMERCIAL_COBERTURA_INSUFICIENTE", error.failures().getFirst().code());
    }

    @Test
    void shouldAccumulateMultipleValidationFailuresWithoutShortCircuiting() {
        var quotation = createQuotation(
                LocalDate.of(2010, 5, 10),
                1985,
                new BigDecimal("600000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        var result = QuotationValidator.validate(quotation, REFERENCE_DATE);

        var error = assertInstanceOf(Error.class, result);
        assertEquals(4, error.failures().size());
        assertTrue(result.toOptional().isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenQuotationIsNull() {
        assertThrows(RuntimeException.class, () -> QuotationValidator.validate(null, REFERENCE_DATE));
    }

    @Test
    void shouldThrowExceptionWhenEvaluationDateIsNull() {
        var quotation = createQuotation(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        assertThrows(RuntimeException.class, () -> QuotationValidator.validate(quotation, null));
    }
}