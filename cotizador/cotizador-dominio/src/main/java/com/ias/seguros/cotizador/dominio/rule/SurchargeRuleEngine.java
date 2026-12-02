package com.ias.seguros.cotizador.dominio.rule;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class SurchargeRuleEngine {
    public static final BigDecimal DEFAULT_BASE_RATE = new BigDecimal("0.035");

    private static final BigDecimal CUSTOMER_UNDER_25_RATE = new BigDecimal("0.020");
    private static final BigDecimal CUSTOMER_OVER_60_RATE = new BigDecimal("0.010");

    private static final BigDecimal VEHICLE_NEW_0_TO_2_YEARS_RATE = new BigDecimal("-0.05");
    private static final BigDecimal VEHICLE_OVER_10_YEARS_RATE = new BigDecimal("0.15");
    private static final BigDecimal USAGE_COMMERCIAL_RATE = new BigDecimal("0.25");

    private static final BigDecimal VAT_19_RATE = new BigDecimal("0.19");

    private SurchargeRuleEngine() {
    }

    private static Function<String, Function<BigDecimal, Function<Quotation, Quotation>>> rateAdjustment() {
        return ruleCode -> rateDelta -> quotation -> quotation.applyRateAdjustment(ruleCode, rateDelta);
    }

    private static Function<String, Function<BigDecimal, Function<Quotation, Quotation>>> multiplier() {
        return ruleCode -> factor -> quotation -> quotation.applyMultiplier(ruleCode, factor);
    }

    private static Function<Quotation, Quotation> when(
            Predicate<Quotation> condition,
            Function<Quotation, Quotation> rule
    ) {
        DomainRequire.notNull(condition, "La condición es requerida");
        DomainRequire.notNull(rule, "La regla es requerida");

        return quotation -> condition.test(quotation) ? rule.apply(quotation) : quotation;
    }

    private static List<Function<Quotation, Quotation>> buildRules(LocalDate referenceDate) {
        int referenceYear = referenceDate.getYear();

        var adjust = rateAdjustment();
        var multiply = multiplier();

        // Customer age rules
        Function<Quotation, Quotation> under25rule = when(
                q -> q.customer().ageAt(referenceDate) < 25,
                adjust.apply("CLIENTE_MENOR_25").apply(CUSTOMER_UNDER_25_RATE)
        );

        Function<Quotation, Quotation> over60rule = when(
                q -> q.customer().ageAt(referenceDate) > 60,
                adjust.apply("CLIENTE_MAYOR_60").apply(CUSTOMER_OVER_60_RATE)
        );

        // Vehicle age rules
        Function<Quotation, Quotation> newVehicleRule = when(
                q -> {
                    int age = q.vehicle().ageAt(referenceYear);
                    return age >= 0 && age <= 2;
                },
                adjust.apply("VEHICULO_NUEVO_0_A_2_ANIOS").apply(VEHICLE_NEW_0_TO_2_YEARS_RATE)
        );

        Function<Quotation, Quotation> oldVehicleRule = when(
                q -> {
                    int age = q.vehicle().ageAt(referenceYear);
                    return age > 10;
                },
                adjust.apply("VEHICULO_ANTIGUO_MAYOR_10_ANIOS").apply(VEHICLE_OVER_10_YEARS_RATE)
        );

        // Vehicle usage type rules
        Function<Quotation, Quotation> commercialUsageRule = when(
                q -> q.vehicle().usageType() == UsageType.COMERCIAL,
                adjust.apply("VEHICULO_USO_COMERCIAL").apply(USAGE_COMMERCIAL_RATE)
        );

        //Coverage factor rule
        Function<Quotation, Quotation> coverageFactorRule = quotation -> {
            CoverageType coverage = quotation.coverageType();
            return multiply.apply("COBERTURA_" + coverage.name()).apply(coverage.factor()).apply(quotation);
        };

        // IVA rule
        Function<Quotation, Quotation> vatRule = quotation -> quotation.applyVat("IVA_19", VAT_19_RATE);

        return List.of(
                under25rule,
                over60rule,
                newVehicleRule,
                oldVehicleRule,
                commercialUsageRule,
                coverageFactorRule,
                vatRule
        );
    }

    public static Function<Quotation, Quotation> composeEngine(LocalDate date) {
        List<Function<Quotation, Quotation>> rules = buildRules(date);

        return List.copyOf(rules).stream()
                .reduce(Function.identity(), Function::andThen);
    }
}
