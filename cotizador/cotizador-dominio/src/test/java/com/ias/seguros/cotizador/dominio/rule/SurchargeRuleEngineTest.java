package com.ias.seguros.cotizador.dominio.rule;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.BirthdayDate;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.EmailAddress;
import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.valueobject.ModelYear;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class SurchargeRuleEngineTest {

    private static final LocalDate QUOTATION_DATE = LocalDate.of(2026, 12, 2);

    private Quotation buildQuotation(LocalDate birthDate, int modelYear, UsageType usage, CoverageType coverage) {
        var customer = new Customer("123456789", "Ana Gómez", new EmailAddress("ana@correo.com"), new BirthdayDate(birthDate));
        var vehicle = new Vehicle("ABC123", "Mazda", Line.AUTOMOVILES, new ModelYear(modelYear), new BigDecimal("100000000"), usage);
        return Quotation.create(customer, vehicle, coverage, SurchargeRuleEngine.DEFAULT_BASE_RATE, QUOTATION_DATE);
    }

    @Test
    void shouldApplyOnlyCoverageAndVatWhenNoRiskRulesMatch() {
        Quotation initial = buildQuotation(LocalDate.of(1990, 5, 10), 2021, UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);
        Function<Quotation, Quotation> engine = SurchargeRuleEngine.composeEngine(QUOTATION_DATE);

        var result = engine.apply(initial);

        assertEquals(List.of("COBERTURA_TERCEROS_BASICO", "IVA_19"), result.appliedRules());
        assertEquals(
                new BigDecimal("3500000.00").multiply(CoverageType.TERCEROS_BASICO.factor()).setScale(2, RoundingMode.HALF_UP),
                result.netPremium()
        );
    }

    @Test
    void shouldApplySurchargeWhenCustomerIsUnder25() {
        var initial = buildQuotation(LocalDate.of(2005, 5, 10), 2021, UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);
        var result = SurchargeRuleEngine.composeEngine(QUOTATION_DATE).apply(initial);

        assertTrue(result.appliedRules().contains("CLIENTE_MENOR_25"));
        assertFalse(result.appliedRules().contains("CLIENTE_MAYOR_60"));
    }

    @Test
    void shouldNotApplyUnder25SurchargeWhenCustomerIsExactly25() {
        var initial = buildQuotation(LocalDate.of(2001, 5, 10), 2021, UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);
        var result = SurchargeRuleEngine.composeEngine(QUOTATION_DATE).apply(initial);

        assertFalse(result.appliedRules().contains("CLIENTE_MENOR_25"));
    }

    @Test
    void shouldApplySurchargeWhenCustomerIsOver60() {
        var initial = buildQuotation(LocalDate.of(1960, 5, 10), 2021, UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);
        var result = SurchargeRuleEngine.composeEngine(QUOTATION_DATE).apply(initial);

        assertTrue(result.appliedRules().contains("CLIENTE_MAYOR_60"));
        assertFalse(result.appliedRules().contains("CLIENTE_MENOR_25"));
    }

    @Test
    void shouldNotApplyOver60SurchargeWhenCustomerIsExactly60() {
        var initial = buildQuotation(LocalDate.of(1966, 5, 10), 2021, UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);
        var result = SurchargeRuleEngine.composeEngine(QUOTATION_DATE).apply(initial);

        assertFalse(result.appliedRules().contains("CLIENTE_MAYOR_60"));
    }

    @Test
    void shouldApplyDiscountWhenVehicleIsBetween0And2YearsOld() {
        var initial = buildQuotation(LocalDate.of(1990, 5, 10), 2025, UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);
        var result = SurchargeRuleEngine.composeEngine(QUOTATION_DATE).apply(initial);

        assertTrue(result.appliedRules().contains("VEHICULO_NUEVO_0_A_2_ANIOS"));
        assertFalse(result.appliedRules().contains("VEHICULO_ANTIGUO_MAYOR_10_ANIOS"));
    }

    @Test
    void shouldApplySurchargeWhenVehicleIsOver10YearsOld() {
        var initial = buildQuotation(LocalDate.of(1990, 5, 10), 2015, UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);
        var result = SurchargeRuleEngine.composeEngine(QUOTATION_DATE).apply(initial);

        assertTrue(result.appliedRules().contains("VEHICULO_ANTIGUO_MAYOR_10_ANIOS"));
        assertFalse(result.appliedRules().contains("VEHICULO_NUEVO_0_A_2_ANIOS"));
    }

    @Test
    void shouldNotApplyOldVehicleSurchargeWhenVehicleIsExactly10YearsOld() {
        var initial = buildQuotation(LocalDate.of(1990, 5, 10), 2016, UsageType.PARTICULAR, CoverageType.TERCEROS_BASICO);
        var result = SurchargeRuleEngine.composeEngine(QUOTATION_DATE).apply(initial);

        assertFalse(result.appliedRules().contains("VEHICULO_ANTIGUO_MAYOR_10_ANIOS"));
    }

    @Test
    void shouldApplySurchargeWhenUsageIsCommercial() {
        var initial = buildQuotation(LocalDate.of(1990, 5, 10), 2021, UsageType.COMERCIAL, CoverageType.TERCEROS_BASICO);
        var result = SurchargeRuleEngine.composeEngine(QUOTATION_DATE).apply(initial);

        assertTrue(result.appliedRules().contains("VEHICULO_USO_COMERCIAL"));
    }

    @Test
    void shouldComposeAllMatchingRulesInExactOrderAndApplyVatAtTheEnd() {
        // Joven (21 años) + Vehículo antiguo (2010) + Uso COMERCIAL + TODO_RIESGO + IVA 19%
        var initial = buildQuotation(LocalDate.of(2005, 5, 10), 2010, UsageType.COMERCIAL, CoverageType.TODO_RIESGO);
        var result = SurchargeRuleEngine.composeEngine(QUOTATION_DATE).apply(initial);

        assertEquals(
                List.of(
                        "CLIENTE_MENOR_25",
                        "VEHICULO_ANTIGUO_MAYOR_10_ANIOS",
                        "VEHICULO_USO_COMERCIAL",
                        "COBERTURA_TODO_RIESGO",
                        "IVA_19"
                ),
                result.appliedRules()
        );

        // Cálculo paso a paso:
        // Base: 3,500,000.00
        // +2% joven: 3,500,000.00 * 1.020 = 3,570,000.00
        // +15% antiguo: 3,570,000.00 * 1.15 = 4,105,500.00
        // +25% comercial: 4,105,500.00 * 1.25 = 5,131,875.00
        // * factor cobertura TODO_RIESGO
        BigDecimal expectedNet = new BigDecimal("5131875.00")
                .multiply(CoverageType.TODO_RIESGO.factor())
                .setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal expectedTotal = expectedNet
                .multiply(new BigDecimal("1.19"))
                .setScale(2, java.math.RoundingMode.HALF_UP);

        assertEquals(expectedNet, result.netPremium());
        assertEquals(expectedTotal, result.totalPremium());
    }

    @Test
    void shouldFailWhenEvaluationDateIsNull() {
        assertThrows(RuntimeException.class, () -> SurchargeRuleEngine.composeEngine(null));
    }
}
