package com.ias.seguros.cotizador.reactivo.practice.day4;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import com.ias.seguros.cotizador.reactivo.in.rest.PremiumOffer;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;

public class FixedQuotationModule {
    // FIX 1: Remplazar Thread.sleep por Mono.delay no bloqueante
    public Mono<PremiumOffer> quotationWithDelay(Customer customer, Vehicle vehicle, CoverageType coverageType, LocalDate date) {

        return Mono.delay(Duration.ofMillis(80))
                .publishOn(Schedulers.parallel())
                .map(ignored -> {
                    Quotation quotation = Quotation.initial(customer, vehicle, coverageType, SurchargeRuleEngine.DEFAULT_BASE_RATE, date);
                    BigDecimal premium = quotation.totalPremium();
                    return PremiumOffer.normal("Tarifador-Delay", premium, quotation);
                });
    }

    // FIX 2: Componer reactivamente con flatMap en lugar de llamar a .block()
    public Mono<PremiumOffer> quotationWithoutNestedBlock(Customer customer, Vehicle vehicle, CoverageType coverageType, LocalDate date, Mono<BigDecimal> remoteRateMono) {
        return Mono.just(Quotation.initial(customer, vehicle, coverageType, null, date))
                .flatMap(q -> remoteRateMono.map(rate -> {
                    Quotation quotation = Quotation.initial(q.customer(), q.vehicle(), q.coverageType(), rate, date);
                    BigDecimal premium = quotation.totalPremium();
                    return PremiumOffer.normal("Tarifador-NoBlock", premium, quotation);
                }));
    }

    // FIX 3: Aislar (I/O) bloqueante en Mono.fromCallable + Schedulers.boundedElastic()
    public Mono<PremiumOffer> quotationFromRateFile(Customer customer, Vehicle vehicle, CoverageType coverageType, LocalDate date, Path rateFile) {
        return Mono.fromCallable(() -> new BigDecimal(Files.readString(rateFile).trim()))
                .subscribeOn(Schedulers.boundedElastic())
                .map(rate -> {
                    Quotation quotation = Quotation.initial(customer, vehicle, coverageType, rate, date);
                    BigDecimal premium = quotation.totalPremium();
                    return PremiumOffer.normal("Tarifador-Archivo", premium, quotation);
                });
    }

}
