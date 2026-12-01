package com.ias.seguros.cotizador.dominio.model.quotation;

import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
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
        Objects.requireNonNull(condition, "La condición es requerida");
        Objects.requireNonNull(rule, "La regla es requerida");

        return quotation -> condition.test(quotation) ? rule.apply(quotation) : quotation;
    }

    private static List<Function<Quotation, Quotation>> buildRules() {
        Integer currentYear = LocalDate.now().getYear();

        var adjust = rateAdjustment();
        var multiply = multiplier();

        // Customer age rules
        Function<Quotation, Quotation> under25rule = when(
                q -> q.customer().age() < 25,
                adjust.apply("CUSTOMER_UNDER_25").apply(CUSTOMER_UNDER_25_RATE)
        );

        Function<Quotation, Quotation> over60rule = when(
                q -> q.customer().age() > 60,
                adjust.apply("CUSTOMER_OVER_60").apply(CUSTOMER_OVER_60_RATE)
        );

        // Vehicle age rules
        Function<Quotation, Quotation> newVehicleRule = when(
                q -> {
                    int age = currentYear - q.vehicle().modelYear().value();
                    return age>= 0 && age <= 2;
                },
                adjust.apply("VEHICLE_NEW_0_TO_2_YEARS").apply(VEHICLE_NEW_0_TO_2_YEARS_RATE)
        );

        Function<Quotation, Quotation> oldVehicleRule = when(
                q -> {
                    int age = currentYear - q.vehicle().modelYear().value();
                    return age>= 0 && age <= 2;
                },
                adjust.apply("VEHICLE_OVER_10_YEARS").apply(VEHICLE_OVER_10_YEARS_RATE)
        );

        // Vehicle usage type rules
        Function<Quotation, Quotation> commercialUsageRule = when(
                q -> q.vehicle().usageType() == UsageType.COMERCIAL,
                adjust.apply("USAGE_COMMERCIAL").apply(USAGE_COMMERCIAL_RATE)
        );

        //Coverage factor rule
        Function<Quotation, Quotation> coverageFactorRule = quotation ->{
            CoverageType coverage = quotation.coverageType();
            return multiply.apply("COVERAGE_" + coverage.name()).apply(coverage.factor()).apply(quotation);
        };

        // IVA rule
        Function<Quotation, Quotation> vatRule = quotation -> quotation.applyVat("VAT_19", VAT_19_RATE);

        return List.of(
                under25rule,
                over60rule,
                newVehicleRule,
                oldVehicleRule,
                coverageFactorRule,
                vatRule,
                commercialUsageRule
        );
    }

    public Function<Quotation, Quotation> composeEngine() {
        List<Function<Quotation, Quotation>> rules = buildRules();

        return List.copyOf(rules).stream()
                .reduce(Function.identity(), Function::andThen);
    }
}
