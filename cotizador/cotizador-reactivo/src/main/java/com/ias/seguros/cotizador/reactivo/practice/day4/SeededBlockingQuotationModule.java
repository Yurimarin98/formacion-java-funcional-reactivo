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
import java.time.LocalDate;

public class SeededBlockingQuotationModule {
    // BLOQUEO 1: Thread.sleep en un flujo que corre en Schedulers.parallel()
    public Mono<PremiumOffer> quotationWithSleep(QuotationRequest request, BigDecimal rate, LocalDate referenceDate) {

        return Mono.just(request)
                .publishOn(Schedulers.parallel())
                .map(r -> {
                    sleepUnchecked(80L);
                    QuotationSummary quotationSummary = QuotationEngine.quotationAndDescribe(r, rate, referenceDate);
                    BigDecimal premium = quotationSummary.quotation().totalPremium();
                    return PremiumOffer.normal("Tarifador-Sleep", premium, quotationSummary);
                });
    }

    // BLOQUEO 2: llamada .block() dentro de un pipeline reactivo
    public Mono<PremiumOffer> quotationWithNestedBlock(QuotationRequest request, Mono<BigDecimal> remoteRateMono, LocalDate referenceDate) {
        return Mono.just(request)
                .publishOn(Schedulers.parallel())
                .map(r -> {
                    BigDecimal rate = remoteRateMono.block();
                    QuotationSummary quotationSummary = QuotationEngine.quotationAndDescribe(r, rate, referenceDate);
                    BigDecimal premium = quotationSummary.quotation().totalPremium();
                    return PremiumOffer.normal("Tarifador-Block", premium, quotationSummary);
                });
    }

    // BLOQUEO 3: lectura de archivo (I/O) bloqueante
    public Mono<PremiumOffer> quotationFromRateFile(QuotationRequest request, Path rateFile, LocalDate referenceDate) {
        return Mono.just(request)
                .publishOn(Schedulers.parallel())
                .map(r -> {
                    sleepUnchecked(80L);
                    String content = readFileUnchecked(rateFile);
                    BigDecimal rate = new BigDecimal(content.trim());
                    QuotationSummary quotationSummary = QuotationEngine.quotationAndDescribe(r, rate, referenceDate);
                    BigDecimal premium = quotationSummary.quotation().totalPremium();
                    return PremiumOffer.normal("Tarifador-Archivo", premium, quotationSummary);
                });
    }

    private void sleepUnchecked(long millis) {
        try {
            Thread.sleep(millis);
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static String readFileUnchecked(Path path) {
        String threadName = Thread.currentThread().getName();
        System.out.println("Leyendo archivo en hilo:" + threadName);
        try {
            return Files.readString(path);
        } catch (Exception e) {
            throw new IllegalStateException("Error leyendo archivo de tasa", e);
        }
    }
}
