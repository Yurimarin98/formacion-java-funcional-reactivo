package com.ias.seguros.cotizador.reactivo.practice.day4;

import com.ias.seguros.cotizador.dominio.QuotationEngine;
import com.ias.seguros.cotizador.dominio.QuotationSummary;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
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
    public Mono<PremiumOffer> quotationWithDelay(QuotationRequest request, BigDecimal rate, LocalDate referenceDate) {

        return Mono.delay(Duration.ofMillis(80))
                .publishOn(Schedulers.parallel())
                .map(ignored -> {
                    QuotationSummary quotationSummary = QuotationEngine.quotationAndDescribe(request, rate, referenceDate);
                    BigDecimal premium = quotationSummary.quotation().totalPremium();
                    return PremiumOffer.normal("Tarifador-Delay", premium, quotationSummary);
                });
    }

    // FIX 2: Componer reactivamente con flatMap en lugar de llamar a .block()
    public Mono<PremiumOffer> quotationWithoutNestedBlock(QuotationRequest request, Mono<BigDecimal> remoteRateMono, LocalDate referenceDate) {
        return Mono.just(request)
                .flatMap(r -> remoteRateMono.map(rate -> {
                    QuotationSummary quotationSummary = QuotationEngine.quotationAndDescribe(r, rate, referenceDate);
                    BigDecimal premium = quotationSummary.quotation().totalPremium();
                    return PremiumOffer.normal("Tarifador-NoBlock", premium, quotationSummary);
                }));
    }

    // FIX 3: Aislar (I/O) bloqueante en Mono.fromCallable + Schedulers.boundedElastic()
    public Mono<PremiumOffer> quotationFromRateFile(QuotationRequest request, Path rateFile, LocalDate referenceDate) {
        return Mono.fromCallable(() -> new BigDecimal(Files.readString(rateFile).trim()))
                .subscribeOn(Schedulers.boundedElastic())
                .map(rate -> {
                    QuotationSummary quotationSummary = QuotationEngine.quotationAndDescribe(request, rate, referenceDate);
                    BigDecimal premium = quotationSummary.quotation().totalPremium();
                    return PremiumOffer.normal("Tarifador-Archivo", premium, quotationSummary);
                });
    }

}
