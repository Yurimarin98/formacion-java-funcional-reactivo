package com.ias.seguros.cotizador.reactivo.in.rest;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Objects;

public record PremiumOffer(
        String pricerName,
        BigDecimal premium,
        Quotation quotation,
        boolean degraded
) {
    public static final Comparator<PremiumOffer> BY_LOWEST_PREMIUM = Comparator.comparing(PremiumOffer::premium);

    public PremiumOffer {
        Objects.requireNonNull(pricerName, "El nombre del tarifador es obligatorio");
        Objects.requireNonNull(premium, "La prima es obligatoria");
        Objects.requireNonNull(quotation, "La cotización es obligatoria");
    }

    public static PremiumOffer normal(String pricerName, BigDecimal premium, Quotation quotation) {
        return new PremiumOffer(pricerName, premium, quotation, false);
    }

    public static PremiumOffer degraded(String pricerName, BigDecimal premium, Quotation quotation) {
        return new PremiumOffer(pricerName, premium, quotation, true);
    }
}
