package com.ias.seguros.cotizador.dominio.model.quotation;

import com.ias.seguros.cotizador.dominio.exception.BusinessRuleViolationException;
import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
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
        DomainRequire.greaterThanZero(basePremium, "El valor total de la prima es obligatorio");
        DomainRequire.notNull(date, "La fecha de cotización es obligatoria");
        validateExpirationDate(date, expirationDate);
        appliedRules = validateAppliedRules(appliedRules);
    }

    public static Quotation create(
            Customer customer,
            Vehicle vehicle,
            CoverageType coverageType
    ) {
        LocalDate dateQuotation = LocalDate.now();
        LocalDate expirationDateQuotation = dateQuotation.plusDays(VALIDITY_DAYS);

        BigDecimal initial = vehicle.comercialValue()
                .multiply(SurchargeRuleEngine.DEFAULT_BASE_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        return new Quotation(
                customer,
                vehicle,
                coverageType,
                initial,
                initial,
                initial,
                dateQuotation,
                expirationDateQuotation,
                List.of()
        );
    }

    public Quotation applyRateAdjustment(String ruleCode, BigDecimal rateDelta) {
        DomainRequire.notBlank(ruleCode, "El código de la regla es requerido");
        DomainRequire.greaterThanZero(rateDelta, "La variación de tasa debe ser mayor a 0");

        BigDecimal updateTotal = netPremium
                .multiply(BigDecimal.ONE.add(rateDelta))
                .setScale(2, RoundingMode.HALF_UP);

        return new Quotation(
                customer,
                vehicle,
                coverageType,
                basePremium,
                updateTotal,
                updateTotal,
                date,
                expirationDate,
                appendRule(ruleCode)
        );
    }

    public Quotation applyMultiplier(String ruleCode, BigDecimal multiplier) {
        DomainRequire.notBlank(ruleCode, "El código de la regla es requerido");
        DomainRequire.greaterThanZero(multiplier, "La variación de tasa debe ser mayor a 0");

        BigDecimal updateTotal = netPremium
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);

        return new Quotation(
                customer,
                vehicle,
                coverageType,
                basePremium,
                updateTotal,
                updateTotal,
                date,
                expirationDate,
                appendRule(ruleCode)
        );
    }

    public Quotation applyVat(String ruleCode, BigDecimal vatRate) {
        DomainRequire.notBlank(ruleCode, "El código de la regla es requerido");
        DomainRequire.greaterThanZero(vatRate, "El IVA debe ser mayor a 0");

        BigDecimal updateTotal = netPremium
                .multiply(vatRate)
                .setScale(2, RoundingMode.HALF_UP);

        return new Quotation(
                customer,
                vehicle,
                coverageType,
                basePremium,
                netPremium,
                updateTotal,
                date,
                expirationDate,
                appendRule(ruleCode)
        );
    }

    private List<String> appendRule(String rule) {
        return Stream.concat(this.appliedRules.stream(), Stream.of(rule))
                .toList();
    }

    private void validateExpirationDate(LocalDate date, LocalDate value) {
        LocalDate expectedExpirationDate = date.plusDays(VALIDITY_DAYS);
        if (!value.equals(expectedExpirationDate)) {
            throw new BusinessRuleViolationException("La cotización solo es válida por %s días".formatted(VALIDITY_DAYS));
        }
    }

    private List<String> validateAppliedRules(List<String> value) {
        DomainRequire.notNull(value, "El listado de reglas aplicadas es requerido");

        return List.copyOf(value);
    }
}
