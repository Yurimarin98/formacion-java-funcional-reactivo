package com.ias.seguros.cotizador.reactivo.in.rest;

import com.ias.seguros.cotizador.dominio.model.Customer;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.Vehicle;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResilientSimulatedPricerTest {
    private final LocalDate EVAL_DATE = LocalDate.of(2026, 12, 15);

    private QuotationRequest buildQuotationRequest(LocalDate birthDate, BigDecimal commercialValue, CoverageType coverage) {
        Customer customer = new Customer("123456789", "Ana Gómez", birthDate);
        Vehicle vehicle = new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2022, commercialValue, UsageType.PARTICULAR);
        return new QuotationRequest(customer, vehicle, coverage);
    }

    @Test
    void shouldSucceedAfterExponentialBackoffRetryWhenInitialAttemptFails() {
        QuotationRequest request = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);

        Deque<Double> rolls = new ArrayDeque<>(List.of(0.10, 0.75));
        ResilientSimulatedPricer pricer = new ResilientSimulatedPricer(
                "Tarifador-Resiliente",
                Duration.ofMillis(50),
                new BigDecimal("0.04"),
                new BigDecimal("0.055"),
                Duration.ofMillis(100),
                2,
                rolls::pop,
                0.30
        );

        StepVerifier.withVirtualTime(() -> pricer.quotation(request, EVAL_DATE))
                .thenAwait(Duration.ofSeconds(2))
                .assertNext(offer -> {
                    assertFalse(offer.degraded());
                    assertEquals(new BigDecimal("1332800.00"), offer.premium());
                })
                .verifyComplete();
    }

    @Test
    void shouldReturnDegradedOfferWhenAllRetriesFail() {
        QuotationRequest request = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);

        Deque<Double> rolls = new ArrayDeque<>(List.of(0.05, 0.12, 0.25));
        ResilientSimulatedPricer pricer = new ResilientSimulatedPricer(
                "Tarifador-Resiliente",
                Duration.ofMillis(50),
                new BigDecimal("0.04"),
                new BigDecimal("0.055"),
                Duration.ofMillis(100),
                2,
                rolls::pop,
                0.30
        );

        StepVerifier.withVirtualTime(() -> pricer.quotation(request, EVAL_DATE))
                .thenAwait(Duration.ofSeconds(2))
                .assertNext(offer -> {
                    assertTrue(offer.degraded());
                    assertEquals(new BigDecimal("1832600.00"), offer.premium());
                })
                .verifyComplete();
    }
}