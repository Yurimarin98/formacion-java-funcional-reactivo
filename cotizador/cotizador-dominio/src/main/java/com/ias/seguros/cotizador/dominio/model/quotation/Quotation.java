package com.ias.seguros.cotizador.dominio.model.quotation;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

public record Quotation(
        Customer customer,
        Vehicle vehicle,
        CoverageType coverageType,
        BigDecimal basePremium,
        BigDecimal netPremium,
        BigDecimal totalPremium,
        LocalDate date,
        LocalDate expirationDate,
        List<String> appliedRules
) {
    private static final int VALIDITY_DAYS = 15;

    public Quotation {
        DomainRequire.notNull(customer, "El cliente es obligatorio");
        DomainRequire.notNull(vehicle, "El vehiculo es obligatorio");
        DomainRequire.notNull(coverageType, "El tipo de cobertura es obligatorio");
        DomainRequire.greaterThanZero(basePremium, "El valor base de la prima es obligatorio");
        DomainRequire.greaterThanZero(netPremium, "El valor neto de la prima es obligatorio");
        DomainRequire.greaterThanZero(totalPremium, "El valor total de la prima es obligatorio");
        DomainRequire.notNull(date, "La fecha de cotización es obligatoria");
        validateExpirationDate(date, expirationDate);
        appliedRules = validateAppliedRules(appliedRules);
    }

    public static Quotation initial(
            Customer customer,
            Vehicle vehicle,
            CoverageType coverageType,
            BigDecimal baseRate,
            LocalDate quotationDate
    ) {
        DomainRequire.notNull(vehicle, "El vehiculo es obligatorio");
        DomainRequire.greaterThanZero(baseRate, "la tasa base debe ser mayor a 0");
        DomainRequire.notNull(quotationDate, "La fecha de cotización es obligatoria");

        LocalDate expiration = quotationDate.plusDays(VALIDITY_DAYS);
        BigDecimal initial = vehicle.comercialValue()
                .multiply(baseRate)
                .setScale(2, RoundingMode.HALF_UP);

        return new Quotation(
                customer,
                vehicle,
                coverageType,
                initial,
                initial,
                initial,
                quotationDate,
                expiration,
                List.of()
        );
    }

    public Quotation applyRateAdjustment(String ruleCode, BigDecimal rateDelta) {
        DomainRequire.notNull(rateDelta, "La variación de tasa es obligatoria");

        return transformNetPremium(ruleCode, net -> net.multiply(BigDecimal.ONE.add(rateDelta)));
    }

    public Quotation applyMultiplier(String ruleCode, BigDecimal multiplier) {
        DomainRequire.greaterThanZero(multiplier, "La variación de tasa debe ser mayor a 0");

        return transformNetPremium(ruleCode, net -> net.multiply(multiplier));
    }

    public Quotation applyVat(String ruleCode, BigDecimal vatRate) {
        DomainRequire.greaterThanZero(vatRate, "El IVA debe ser mayor a 0");

        String normalizeCode = DomainRequire.notBlank(ruleCode, "El código de la regla es requerido");
        BigDecimal updateTotal = scale(netPremium.multiply(BigDecimal.ONE.add(vatRate)));

        return new Quotation(
                customer,
                vehicle,
                coverageType,
                basePremium,
                netPremium,
                updateTotal,
                date,
                expirationDate,
                appendRule(normalizeCode)
        );
    }

    private Quotation transformNetPremium(String ruleCode, Function<BigDecimal, BigDecimal> operation) {
        String normalizeCode = DomainRequire.notBlank(ruleCode, "El código de la regla es requerido");

        BigDecimal updateNet = scale(operation.apply(netPremium));

        return new Quotation(
                customer,
                vehicle,
                coverageType,
                basePremium,
                updateNet,
                updateNet,
                date,
                expirationDate,
                appendRule(normalizeCode)
        );
    }

    private static BigDecimal scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private List<String> appendRule(String rule) {
        return Stream.concat(this.appliedRules.stream(), Stream.of(rule))
                .toList();
    }

    private static void validateExpirationDate(LocalDate date, LocalDate expirationDate) {
        DomainRequire.notNull(expirationDate, "La fecha de vencimiento es obligatoria");
        LocalDate expectedExpirationDate = date.plusDays(VALIDITY_DAYS);
        if (!expirationDate.equals(expectedExpirationDate)) {
            throw new IllegalArgumentException("La cotización solo es válida por %s días".formatted(VALIDITY_DAYS));
        }
    }

    private static List<String> validateAppliedRules(List<String> value) {
        DomainRequire.notNull(value, "El listado de reglas aplicadas es requerido");

        return List.copyOf(value);
    }
}
