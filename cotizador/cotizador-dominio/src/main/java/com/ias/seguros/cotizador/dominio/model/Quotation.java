package com.ias.seguros.cotizador.dominio.model;

import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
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
        coverageType = coverageType == null ? CoverageType.NO_ESPECIFICADO : coverageType;
        basePremium = basePremium == null ? BigDecimal.ZERO : basePremium;
        netPremium = netPremium == null ? BigDecimal.ZERO : netPremium;
        totalPremium = totalPremium == null ? BigDecimal.ZERO : totalPremium;
        appliedRules = appliedRules == null ? List.of() : List.copyOf(appliedRules);
    }

    public static Quotation initial(
            QuotationRequest request,
            BigDecimal baseRate,
            LocalDate referenceDate
    ) {
        LocalDate expiration = referenceDate == null ? null : referenceDate.plusDays(VALIDITY_DAYS);
        BigDecimal initial = request.vehicle().comercialValue() == null
                || request.vehicle().comercialValue().signum() <= 0
                || baseRate == null
                || baseRate.signum() <= 0
                ? BigDecimal.ZERO
                : request.vehicle().comercialValue().multiply(baseRate).setScale(2, RoundingMode.HALF_UP);

        return new Quotation(
                request.customer(),
                request.vehicle(),
                request.coverageType(),
                initial,
                initial,
                initial,
                referenceDate,
                expiration,
                List.of("TASA_BASE")
        );
    }

    public boolean hasValidExpirationDate(LocalDate date, LocalDate expirationDate) {
        if (date == null || expirationDate == null) {
            return false;
        }
        return expirationDate.equals(date.plusDays(VALIDITY_DAYS));
    }

    public Quotation applyRateAdjustment(String ruleCode, BigDecimal rateDelta) {
        if (rateDelta == null) {
            return this;
        }

        BigDecimal factor = BigDecimal.ONE.add(rateDelta);
        return transformNetPremium(ruleCode, net -> net.multiply(factor));
    }

    public Quotation applyMultiplier(String ruleCode, BigDecimal multiplier) {
        if (multiplier == null || multiplier.signum() <= 0) {
            return this;
        }

        return transformNetPremium(ruleCode, net -> net.multiply(multiplier));
    }

    public Quotation applyVat(String ruleCode, BigDecimal vatRate) {
        if (vatRate == null || vatRate.signum() <= 0) {
            return this;
        }

        String normalizeCode = DomainRequire.trimOrNull(ruleCode);
        BigDecimal factor = BigDecimal.ONE.add(vatRate);
        BigDecimal updateTotal = scale(netPremium.multiply(factor));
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
        if (ruleCode == null || operation == null) {
            return this;
        }

        String normalizeCode = ruleCode.trim();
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
}
