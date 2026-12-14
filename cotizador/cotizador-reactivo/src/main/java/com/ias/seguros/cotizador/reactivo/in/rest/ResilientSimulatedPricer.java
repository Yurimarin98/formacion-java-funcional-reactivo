package com.ias.seguros.cotizador.reactivo.in.rest;

import com.ias.seguros.cotizador.dominio.QuotationEngine;
import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;

public class ResilientSimulatedPricer implements PricerPort {

    private static final Logger log = LoggerFactory.getLogger(ResilientSimulatedPricer.class);
    private static final double DEFAULT_FAILURE_RATE = 0.30;

    private final String name;
    private final Duration latency;
    private final BigDecimal baseRate;
    private final BigDecimal degradedRate;

    private final Duration initialBackoff;
    private final int maxRetries;

    private final DoubleSupplier randomService;
    private final double failureProbability;

    public ResilientSimulatedPricer(
            String name,
            Duration latency,
            BigDecimal baseRate,
            BigDecimal degradedRate,
            Duration initialBackoff,
            int maxRetries
    ) {
        this(
                name,
                latency,
                baseRate,
                degradedRate,
                initialBackoff,
                maxRetries,
                () -> ThreadLocalRandom.current().nextDouble(),
                DEFAULT_FAILURE_RATE
        );
    }

    public ResilientSimulatedPricer(
            String name,
            Duration latency,
            BigDecimal baseRate,
            BigDecimal degradedRate,
            Duration initialBackoff,
            int maxRetries,
            DoubleSupplier randomService,
            double failureProbability
    ) {
        this.name = Objects.requireNonNull(name, "El nombre del tarifador es obligatorio");
        this.latency = Objects.requireNonNull(latency, "La latencia es obligatoria");
        this.baseRate = Objects.requireNonNull(baseRate, "La tasa base es obligatoria");
        this.degradedRate = Objects.requireNonNull(degradedRate, "La tasa degradada es obligatoria");
        this.initialBackoff = Objects.requireNonNull(initialBackoff, "El backoff inicial es obligatorio");
        if (maxRetries < 0) {
            throw new IllegalArgumentException("El número máximo de reintentos no puede ser negativo");
        }
        if (failureProbability < 0.0 || failureProbability > 1.0) {
            throw new IllegalArgumentException("La probabilidad de fallo debe estar entre 0.0 y 1.0");
        }
        this.maxRetries = maxRetries;
        this.failureProbability = failureProbability;
        this.randomService = Objects.requireNonNull(randomService, "La fuente aleatoria es obligatoria");
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Mono<PremiumOffer> quotation(Customer customer, Vehicle vehicle, CoverageType coverageType) {
        return Mono.defer(() -> attemptQuotation(customer, vehicle, coverageType)
                .retryWhen(Retry.backoff(maxRetries, initialBackoff)
                        .jitter(0.2)
                        .doBeforeRetry(signal -> log.warn(
                                "[Retry] {} - intentos {} tras error {}",
                                name,
                                signal.totalRetriesInARow() + 1,
                                signal.failure().getMessage()
                        )))
                .onErrorResume(error -> {
                    log.warn(
                            "[degraded] {} - agotados los reintentos ({}), retornando oferta degradada. Causa: {}",
                            name,
                            maxRetries,
                            error.getMessage()
                    );
                    return Mono.just(buildDegradedOffer(customer, vehicle, coverageType));
                }));
    }

    private Mono<PremiumOffer> attemptQuotation(Customer customer, Vehicle vehicle, CoverageType coverageType) {
        return Mono.delay(latency)
                .flatMap(ignored -> {
                    double roll = randomService.getAsDouble();
                    if (roll < failureProbability) {
                        return Mono.error(new IllegalStateException(
                                "Fallo simulado (30%) en " + name + "[roll=" + roll + "]"
                        ));
                    }
                    Quotation quotation = QuotationEngine.quotationAndDescribe(customer, vehicle, coverageType, baseRate, LocalDate.now()).quotation();

                    return Mono.just(PremiumOffer.normal(name, quotation.totalPremium(), quotation));
                });
    }

    private PremiumOffer buildDegradedOffer(Customer customer, Vehicle vehicle, CoverageType coverageType) {
        Quotation quotation = QuotationEngine.quotationAndDescribe(customer, vehicle, coverageType, degradedRate, LocalDate.now()).quotation();

        return PremiumOffer.degraded(name, quotation.totalPremium(), quotation);
    }
}
