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
import java.time.LocalDate;

public class SeededBlockingQuotationModule {
    // BLOQUEO 1: Thread.sleep en un flujo que corre en Schedulers.parallel()
    public Mono<PremiumOffer> quotationWithSleep(Customer customer, Vehicle vehicle, CoverageType coverageType, LocalDate date) {

        return Mono.just(Quotation.initial(customer, vehicle, coverageType, SurchargeRuleEngine.DEFAULT_BASE_RATE, date))
                .publishOn(Schedulers.parallel())
                .map(q -> {
                    sleepUnchecked(80L);
                    BigDecimal premium = q.totalPremium();
                    return PremiumOffer.normal("Tarifador-Sleep", premium, q);
                });
    }

    // BLOQUEO 2: llamada .block() dentro de un pipeline reactivo
    public Mono<PremiumOffer> quotationWithNestedBlock(Customer customer, Vehicle vehicle, CoverageType coverageType, LocalDate date, Mono<BigDecimal> remoteRateMono) {
        return Mono.just(Quotation.initial(customer, vehicle, coverageType, null, date))
                .publishOn(Schedulers.parallel())
                .map(q -> {
                    BigDecimal rate = remoteRateMono.block();
                    Quotation quotation = Quotation.initial(q.customer(), q.vehicle(), q.coverageType(), rate, date);
                    BigDecimal premium = quotation.totalPremium();
                    return PremiumOffer.normal("Tarifador-Block", premium, quotation);
                });
    }

    // BLOQUEO 3: lectura de archivo (I/O) bloqueante
    public Mono<PremiumOffer> quotationFromRateFile(Customer customer, Vehicle vehicle, CoverageType coverageType, LocalDate date, Path rateFile) {
        return Mono.just(Quotation.initial(customer, vehicle, coverageType, null, date))
                .publishOn(Schedulers.parallel())
                .map(q -> {
                    sleepUnchecked(80L);
                    String content = readFileUnchecked(rateFile);
                    BigDecimal rate = new BigDecimal(content.trim());
                    Quotation quotation = Quotation.initial(q.customer(), q.vehicle(), q.coverageType(), rate, date);
                    BigDecimal premium = quotation.totalPremium();
                    return PremiumOffer.normal("Tarifador-Block", premium, quotation);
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
