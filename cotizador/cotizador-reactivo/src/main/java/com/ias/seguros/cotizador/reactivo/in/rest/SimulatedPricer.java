package com.ias.seguros.cotizador.reactivo.in.rest;

import com.ias.seguros.cotizador.dominio.QuotationEngine;
import com.ias.seguros.cotizador.dominio.QuotationSummary;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;

public class SimulatedPricer implements PricerPort {
    private final String name;
    private final Duration delay;
    private final BigDecimal rate;

    public SimulatedPricer(String name, Duration delay, BigDecimal rate) {
        this.name = name;
        this.delay = delay;
        this.rate = rate;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Mono<PremiumOffer> quotation(QuotationRequest request, LocalDate referenceDate) {
        QuotationSummary quotationSummary = QuotationEngine.quotationAndDescribe(request, rate, referenceDate);
        BigDecimal premium = quotationSummary.quotation().totalPremium();

        return Mono.delay(delay)
                .map(ignored -> PremiumOffer.normal(name, premium, quotationSummary));
    }
}
