package com.ias.seguros.cotizador.dominio.validation.quotationrequest;

import com.ias.seguros.cotizador.dominio.model.Customer;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.Vehicle;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class QuotationRequestRulesTest {

    private static final LocalDate EVAL_DATE = LocalDate.of(2026, 12, 9);

    @Test
    void shouldThrowWhenEvaluationDateIsNull() {
        assertThrows(
                RuntimeException.class,
                () -> QuotationRequestRules.buildRules(null, QuotationRequestPolicyLimits.DEFAULT)
        );
    }

    @Test
    void shouldFallbackToDefaultLimitsWhenLimitsIsNull() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(EVAL_DATE, null);
        QuotationRequest underage = quotationRequestWithCustomer(
                new Customer("12345678", "Ana Pérez", EVAL_DATE.minusYears(17))
        );

        assertTrue(rules.get(QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD).test(underage));
    }

    @Test
    void shouldFailDocumentAndNameWhenBlank() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest blankCustomerFields = quotationRequestWithCustomer(
                new Customer("  ", "", EVAL_DATE.minusYears(25))
        );

        assertTrue(rules.get(QuotationRequestErrorCode.DOCUMENTO_VACIO).test(blankCustomerFields));
        assertTrue(rules.get(QuotationRequestErrorCode.NOMBRE_VACIO).test(blankCustomerFields));
    }

    @Test
    void shouldPassDocumentAndNameWhenPresent() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest validCustomer = quotationRequestWithCustomer(
                new Customer("12345678", "Ana Pérez", EVAL_DATE.minusYears(25))
        );

        assertFalse(rules.get(QuotationRequestErrorCode.DOCUMENTO_VACIO).test(validCustomer));
        assertFalse(rules.get(QuotationRequestErrorCode.NOMBRE_VACIO).test(validCustomer));
    }

    @Test
    void shouldSkipPlateInvalidWhenPlateIsBlank() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest blankPlate = quotationRequestWithVehicle(
                new Vehicle("   ", "Mazda", LineType.AUTOMOVILES, 2022, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertTrue(rules.get(QuotationRequestErrorCode.PLACA_VACIA).test(blankPlate));
        assertFalse(rules.get(QuotationRequestErrorCode.PLACA_INVALIDA).test(blankPlate));
    }

    @Test
    void shouldFailPlateInvalidWhenFormatDoesNotMatch() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest invalidPlate = quotationRequestWithVehicle(
                new Vehicle("12AB", "Mazda", LineType.AUTOMOVILES, 2022, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertTrue(rules.get(QuotationRequestErrorCode.PLACA_INVALIDA).test(invalidPlate));
    }

    @Test
    void shouldFailBrandWhenBlank() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest blankBrand = quotationRequestWithVehicle(
                new Vehicle("ABC123", "  ", LineType.AUTOMOVILES, 2022, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertTrue(rules.get(QuotationRequestErrorCode.MARCA_VACIA).test(blankBrand));
    }

    @Test
    void shouldSkipFutureAndUnderageRulesWhenBirthDateIsMissing() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest missingBirthDate = quotationRequestWithCustomer(
                new Customer("12345678", "Ana Pérez", null)
        );

        assertTrue(rules.get(QuotationRequestErrorCode.FECHA_NACIMIENTO_VACIA).test(missingBirthDate));
        assertFalse(rules.get(QuotationRequestErrorCode.FECHA_NACIMIENTO_FUTURA).test(missingBirthDate));
        assertFalse(rules.get(QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD).test(missingBirthDate));
    }

    @Test
    void shouldSkipUnderageRuleWhenBirthDateIsInTheFuture() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest futureBirthDate = quotationRequestWithCustomer(
                new Customer("12345678", "Ana Pérez", EVAL_DATE.plusDays(1))
        );

        assertTrue(rules.get(QuotationRequestErrorCode.FECHA_NACIMIENTO_FUTURA).test(futureBirthDate));
        assertFalse(rules.get(QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD).test(futureBirthDate));
    }

    @Test
    void shouldFailWhenDriverIsUnderMinimumAge() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest underage = quotationRequestWithCustomer(
                new Customer("12345678", "Ana Pérez", EVAL_DATE.minusYears(17))
        );

        assertTrue(rules.get(QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD).test(underage));
    }

    @Test
    void shouldSkipModelDependentRulesWhenModelYearIsMissing() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest missingModel = quotationRequestWithVehicle(
                new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, null, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertTrue(rules.get(QuotationRequestErrorCode.MODELO_VACIO).test(missingModel));
        assertFalse(rules.get(QuotationRequestErrorCode.MODELO_VEHICULO_NO_ASEGURABLE).test(missingModel));
        assertFalse(rules.get(QuotationRequestErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO).test(missingModel));
    }

    @Test
    void shouldFailWhenModelYearIsBelowMinimum() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest oldModel = quotationRequestWithVehicle(
                new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 1989, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertTrue(rules.get(QuotationRequestErrorCode.MODELO_VEHICULO_NO_ASEGURABLE).test(oldModel));
    }

    @Test
    void shouldFailWhenVehicleIsTooOldForFullCoverage() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest oldForFullCoverage = new QuotationRequest(
                validCustomer(),
                new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2010, new BigDecimal("50000000"), UsageType.PARTICULAR),
                CoverageType.TODO_RIESGO
        );

        assertTrue(rules.get(QuotationRequestErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO).test(oldForFullCoverage));
    }

    @Test
    void shouldSkipCommercialValueDependentRulesWhenValueIsNull() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest nullValue = quotationRequestWithVehicle(
                new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2022, null, UsageType.PARTICULAR)
        );

        assertTrue(rules.get(QuotationRequestErrorCode.VALOR_COMERCIAL_NO_POSITIVO).test(nullValue));
        assertFalse(rules.get(QuotationRequestErrorCode.VALOR_COMERCIAL_EXCEDIDO).test(nullValue));
    }

    @Test
    void shouldSkipExceededRuleWhenCommercialValueIsNotPositive() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest zeroValue = quotationRequestWithVehicle(
                new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2022, BigDecimal.ZERO, UsageType.PARTICULAR)
        );

        assertTrue(rules.get(QuotationRequestErrorCode.VALOR_COMERCIAL_NO_POSITIVO).test(zeroValue));
        assertFalse(rules.get(QuotationRequestErrorCode.VALOR_COMERCIAL_EXCEDIDO).test(zeroValue));
    }

    @Test
    void shouldFailWhenCommercialValueExceedsMaximum() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest exceededValue = quotationRequestWithVehicle(
                new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2022, new BigDecimal("600000000"), UsageType.PARTICULAR)
        );

        assertTrue(rules.get(QuotationRequestErrorCode.VALOR_COMERCIAL_EXCEDIDO).test(exceededValue));
    }

    @Test
    void shouldFailWhenCommercialVehicleHasBasicThirdPartyCoverage() {
        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = QuotationRequestRules.buildRules(
                EVAL_DATE,
                QuotationRequestPolicyLimits.DEFAULT
        );
        QuotationRequest commercialBasicThirdParty = new QuotationRequest(
                validCustomer(),
                new Vehicle("ABC123", "Chevrolet", LineType.AUTOMOVILES, 2022, new BigDecimal("80000000"), UsageType.COMERCIAL),
                CoverageType.TERCEROS_BASICO
        );

        assertTrue(
                rules.get(QuotationRequestErrorCode.USO_COMERCIAL_COBERTURA_INSUFICIENTE)
                        .test(commercialBasicThirdParty)
        );
    }

    private static QuotationRequest quotationRequestWithCustomer(Customer customer) {
        return new QuotationRequest(customer, validVehicle(), CoverageType.TODO_RIESGO);
    }

    private static QuotationRequest quotationRequestWithVehicle(Vehicle vehicle) {
        return new QuotationRequest(validCustomer(), vehicle, CoverageType.TODO_RIESGO);
    }

    private static Customer validCustomer() {
        return new Customer("12345678", "Ana Pérez", LocalDate.of(1990, 5, 10));
    }

    private static Vehicle validVehicle() {
        return new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2022, new BigDecimal("50000000"), UsageType.PARTICULAR);
    }
}