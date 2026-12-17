package com.ias.seguros.cotizador.dominio.validation.quotationrequest;

import com.ias.seguros.cotizador.dominio.model.Customer;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.Vehicle;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import com.ias.seguros.cotizador.dominio.validation.Ok;
import com.ias.seguros.cotizador.dominio.validation.Error;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotationRequestValidatorTest {
    private static final LocalDate EVAL_DATE = LocalDate.of(2026, 12, 3);

    private QuotationRequest buildQuotationRequest(
            LocalDate birthDate,
            int modelYear,
            BigDecimal commercialValue,
            UsageType usageType,
            CoverageType coverageType
    ) {
        Customer customer = new Customer("123456789", "Ana Gómez", birthDate);
        Vehicle vehicle = new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, modelYear, commercialValue, usageType);
        return new QuotationRequest(customer, vehicle, coverageType);
    }

    @Test
    void shouldReturnOkWhenAllRulesPass() {
        QuotationRequest request = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        var result = QuotationRequestValidator.validate(request, EVAL_DATE);

        var ok = assertInstanceOf(Ok.class, result);
        assertEquals(List.of(), ok.value());
    }

    @Test
    void shouldReturnErrorWhenDriverIsUnder18() {
        var quotation = buildQuotationRequest(
                LocalDate.of(2010, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("CONDUCTOR_MENOR_EDAD", error.failures().getFirst().code());
    }

    @Test
    void shouldAcceptDriverExactly18YearsOld() {
        var quotation = buildQuotationRequest(
                EVAL_DATE.minusYears(18),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        assertInstanceOf(Ok.class, result);
    }

    @Test
    void shouldReturnErrorWhenVehicleModelYearIsBefore1990() {
        var quotation = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                1989,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("MODELO_VEHICULO_NO_ASEGURABLE", error.failures().getFirst().code());
    }

    @Test
    void shouldAcceptVehicleModelYearEqualTo1990() {
        var quotation = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                1990,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        assertInstanceOf(Ok.class, result);
    }

    @Test
    void shouldReturnErrorWhenVehicleIsTooOldForFullCoverage() {
        var quotation = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                2010,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("VEHICULO_ANTIGUO_TODO_RIESGO", error.failures().getFirst().code());
    }

    @Test
    void shouldAcceptFullCoverageWhenVehicleIsExactly15YearsOld() {
        var quotation = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                2011,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        assertInstanceOf(Ok.class, result);
    }

    @Test
    void shouldReturnErrorWhenCommercialValueExceedsLimit() {
        var quotation = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("500000001"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("VALOR_COMERCIAL_EXCEDIDO", error.failures().getFirst().code());
    }

    @Test
    void shouldAcceptCommercialValueEqualToMaxLimit() {
        var quotation = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("500000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        assertInstanceOf(Ok.class, result);
    }

    @Test
    void shouldReturnErrorWhenCommercialVehicleHasThirdPartyCoverage() {
        var quotation = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.COMERCIAL,
                CoverageType.TERCEROS_BASICO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        Error<?> error = assertInstanceOf(Error.class, result);
        assertEquals(1, error.failures().size());
        assertEquals("USO_COMERCIAL_COBERTURA_INSUFICIENTE", error.failures().getFirst().code());
    }

    @Test
    void shouldAccumulateMultipleValidationFailuresWithoutShortCircuiting() {
        var quotation = buildQuotationRequest(
                LocalDate.of(2010, 5, 10),
                1985,
                new BigDecimal("600000000"),
                UsageType.PARTICULAR,
                CoverageType.TODO_RIESGO
        );

        var result = QuotationRequestValidator.validate(quotation, EVAL_DATE);

        var error = assertInstanceOf(Error.class, result);
        assertEquals(4, error.failures().size());
        assertTrue(result.toOptional().isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenEvaluationDateIsNull() {
        var quotation = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR,
                CoverageType.TERCEROS_BASICO
        );

        assertThrows(RuntimeException.class, () -> QuotationRequestValidator.validate(quotation, null));
    }
}