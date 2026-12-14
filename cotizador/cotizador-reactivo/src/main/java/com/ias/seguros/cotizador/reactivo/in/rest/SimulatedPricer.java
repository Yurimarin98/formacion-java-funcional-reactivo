package com.ias.seguros.cotizador.reactivo.in.rest;

import com.ias.seguros.cotizador.dominio.QuotationEngine;
import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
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
    public Mono<PremiumOffer> quotation(Customer customer, Vehicle vehicle, CoverageType coverageType) {
        Quotation quotation = QuotationEngine.quotationAndDescribe(customer, vehicle, coverageType, rate, LocalDate.now()).quotation();

        return Mono.delay(delay)
                .map(ignored -> PremiumOffer.normal(name, quotation.totalPremium(), quotation));
    }
}
