package com.ias.seguros.cotizador.dominio.validation.quotation;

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
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class QuotationRulesTest {

    private static final LocalDate EVAL_DATE = LocalDate.of(2026, 12, 9);

    @Test
    void shouldThrowWhenEvaluationDateIsNull() {
        assertThrows(
                RuntimeException.class,
                () -> QuotationRules.buildRules(null, QuotationPolicyLimits.DEFAULT)
        );
    }

    @Test
    void shouldFallbackToDefaultLimitsWhenLimitsIsNull() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(EVAL_DATE, null);
        Quotation underage = quotationWithCustomer(
                new Customer("12345678", "Ana Pérez", EVAL_DATE.minusYears(17))
        );

        assertFalse(rules.get(QuotationErrorCode.CONDUCTOR_MENOR_EDAD).test(underage));
    }

    @Test
    void shouldFailDocumentAndNameWhenBlank() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation blankCustomerFields = quotationWithCustomer(
                new Customer("  ", "", EVAL_DATE.minusYears(25))
        );

        assertFalse(rules.get(QuotationErrorCode.DOCUMENTO_VACIO).test(blankCustomerFields));
        assertFalse(rules.get(QuotationErrorCode.NOMBRE_VACIO).test(blankCustomerFields));
    }

    @Test
    void shouldPassDocumentAndNameWhenPresent() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation validCustomer = quotationWithCustomer(
                new Customer("12345678", "Ana Pérez", EVAL_DATE.minusYears(25))
        );

        assertTrue(rules.get(QuotationErrorCode.DOCUMENTO_VACIO).test(validCustomer));
        assertTrue(rules.get(QuotationErrorCode.NOMBRE_VACIO).test(validCustomer));
    }

    @Test
    void shouldSkipPlateInvalidWhenPlateIsBlank() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation blankPlate = quotationWithVehicle(
                new Vehicle("   ", "Mazda", Line.AUTOMOVILES, 2022, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertFalse(rules.get(QuotationErrorCode.PLACA_VACIA).test(blankPlate));
        assertTrue(rules.get(QuotationErrorCode.PLACA_INVALIDA).test(blankPlate));
    }

    @Test
    void shouldFailPlateInvalidWhenFormatDoesNotMatch() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation invalidPlate = quotationWithVehicle(
                new Vehicle("12AB", "Mazda", Line.AUTOMOVILES, 2022, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertFalse(rules.get(QuotationErrorCode.PLACA_INVALIDA).test(invalidPlate));
    }

    @Test
    void shouldFailBrandWhenBlank() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation blankBrand = quotationWithVehicle(
                new Vehicle("ABC123", "  ", Line.AUTOMOVILES, 2022, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertFalse(rules.get(QuotationErrorCode.MARCA_VACIA).test(blankBrand));
    }

    @Test
    void shouldSkipFutureAndUnderageRulesWhenBirthDateIsMissing() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation missingBirthDate = quotationWithCustomer(
                new Customer("12345678", "Ana Pérez", null)
        );

        assertFalse(rules.get(QuotationErrorCode.FECHA_NACIMIENTO_VACIA).test(missingBirthDate));
        assertTrue(rules.get(QuotationErrorCode.FECHA_NACIMIENTO_FUTURA).test(missingBirthDate));
        assertTrue(rules.get(QuotationErrorCode.CONDUCTOR_MENOR_EDAD).test(missingBirthDate));
    }

    @Test
    void shouldSkipUnderageRuleWhenBirthDateIsInTheFuture() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation futureBirthDate = quotationWithCustomer(
                new Customer("12345678", "Ana Pérez", EVAL_DATE.plusDays(1))
        );

        assertFalse(rules.get(QuotationErrorCode.FECHA_NACIMIENTO_FUTURA).test(futureBirthDate));
        assertTrue(rules.get(QuotationErrorCode.CONDUCTOR_MENOR_EDAD).test(futureBirthDate));
    }

    @Test
    void shouldFailWhenDriverIsUnderMinimumAge() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation underage = quotationWithCustomer(
                new Customer("12345678", "Ana Pérez", EVAL_DATE.minusYears(17))
        );

        assertFalse(rules.get(QuotationErrorCode.CONDUCTOR_MENOR_EDAD).test(underage));
    }

    @Test
    void shouldSkipModelDependentRulesWhenModelYearIsMissing() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation missingModel = quotationWithVehicle(
                new Vehicle("ABC123", "Mazda", Line.AUTOMOVILES, null, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertFalse(rules.get(QuotationErrorCode.MODELO_VACIO).test(missingModel));
        assertTrue(rules.get(QuotationErrorCode.MODELO_VEHICULO_NO_ASEGURABLE).test(missingModel));
        assertTrue(rules.get(QuotationErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO).test(missingModel));
    }

    @Test
    void shouldFailWhenModelYearIsBelowMinimum() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation oldModel = quotationWithVehicle(
                new Vehicle("ABC123", "Mazda", Line.AUTOMOVILES, 1989, new BigDecimal("50000000"), UsageType.PARTICULAR)
        );

        assertFalse(rules.get(QuotationErrorCode.MODELO_VEHICULO_NO_ASEGURABLE).test(oldModel));
    }

    @Test
    void shouldFailWhenVehicleIsTooOldForFullCoverage() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation oldForFullCoverage = Quotation.initial(
                validCustomer(),
                new Vehicle("ABC123", "Mazda", Line.AUTOMOVILES, 2010, new BigDecimal("50000000"), UsageType.PARTICULAR),
                CoverageType.TODO_RIESGO,
                SurchargeRuleEngine.DEFAULT_BASE_RATE,
                LocalDate.now()
        );

        assertFalse(rules.get(QuotationErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO).test(oldForFullCoverage));
    }

    @Test
    void shouldSkipCommercialValueDependentRulesWhenValueIsNull() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation nullValue = quotationWithVehicle(
                new Vehicle("ABC123", "Mazda", Line.AUTOMOVILES, 2022, null, UsageType.PARTICULAR)
        );

        assertFalse(rules.get(QuotationErrorCode.VALOR_COMERCIAL_VACIO).test(nullValue));
        assertTrue(rules.get(QuotationErrorCode.VALOR_COMERCIAL_NO_POSITIVO).test(nullValue));
        assertTrue(rules.get(QuotationErrorCode.VALOR_COMERCIAL_EXCEDIDO).test(nullValue));
    }

    @Test
    void shouldSkipExceededRuleWhenCommercialValueIsNotPositive() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation zeroValue = quotationWithVehicle(
                new Vehicle("ABC123", "Mazda", Line.AUTOMOVILES, 2022, BigDecimal.ZERO, UsageType.PARTICULAR)
        );

        assertFalse(rules.get(QuotationErrorCode.VALOR_COMERCIAL_NO_POSITIVO).test(zeroValue));
        assertTrue(rules.get(QuotationErrorCode.VALOR_COMERCIAL_EXCEDIDO).test(zeroValue));
    }

    @Test
    void shouldFailWhenCommercialValueExceedsMaximum() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation exceededValue = quotationWithVehicle(
                new Vehicle("ABC123", "Mazda", Line.AUTOMOVILES, 2022, new BigDecimal("600000000"), UsageType.PARTICULAR)
        );

        assertFalse(rules.get(QuotationErrorCode.VALOR_COMERCIAL_EXCEDIDO).test(exceededValue));
    }

    @Test
    void shouldFailWhenCommercialVehicleHasBasicThirdPartyCoverage() {
        Map<QuotationErrorCode, Predicate<Quotation>> rules = QuotationRules.buildRules(
                EVAL_DATE,
                QuotationPolicyLimits.DEFAULT
        );
        Quotation commercialBasicThirdParty = Quotation.initial(
                validCustomer(),
                new Vehicle("ABC123", "Chevrolet", Line.AUTOMOVILES, 2022, new BigDecimal("80000000"), UsageType.COMERCIAL),
                CoverageType.TERCEROS_BASICO,
                SurchargeRuleEngine.DEFAULT_BASE_RATE,
                LocalDate.now()
        );

        assertFalse(
                rules.get(QuotationErrorCode.USO_COMERCIAL_COBERTURA_INSUFICIENTE)
                        .test(commercialBasicThirdParty)
        );
    }

    private static Quotation quotationWithCustomer(Customer customer) {
        return Quotation.initial(customer, validVehicle(), CoverageType.TODO_RIESGO, SurchargeRuleEngine.DEFAULT_BASE_RATE, LocalDate.now());
    }

    private static Quotation quotationWithVehicle(Vehicle vehicle) {
        return Quotation.initial(validCustomer(), vehicle, CoverageType.TODO_RIESGO, SurchargeRuleEngine.DEFAULT_BASE_RATE, LocalDate.now());
    }

    private static Customer validCustomer() {
        return new Customer("12345678", "Ana Pérez", LocalDate.of(1990, 5, 10));
    }

    private static Vehicle validVehicle() {
        return new Vehicle("ABC123", "Mazda", Line.AUTOMOVILES, 2022, new BigDecimal("50000000"), UsageType.PARTICULAR);
    }
}