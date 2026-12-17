package com.ias.seguros.cotizador.reactivo.practice.day4;

import com.ias.seguros.cotizador.dominio.model.Customer;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.Vehicle;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import reactor.blockhound.BlockHound;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FixedQuotationModuleTest {
    private final FixedQuotationModule module = new FixedQuotationModule();
    private final LocalDate EVAL_DATE = LocalDate.of(2026, 12, 15);

    private QuotationRequest buildQuotationRequest(LocalDate birthDate, BigDecimal commercialValue, CoverageType coverage) {
        Customer customer = new Customer("123456789", "Ana Gómez", birthDate);
        Vehicle vehicle = new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2022, commercialValue, UsageType.PARTICULAR);
        return new QuotationRequest(customer, vehicle, coverage);
    }

    @BeforeAll
    static void installBlockHound() {
        BlockHound.install();
    }

    @Test
    void shouldCompleteWithDelayWithoutBlockingOperationError() {
        QuotationRequest request = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("50000000"), CoverageType.TERCEROS_BASICO);
        BigDecimal BASE_RATE = SurchargeRuleEngine.DEFAULT_BASE_RATE;

        StepVerifier.create(module.quotationWithDelay(request, BASE_RATE, EVAL_DATE))
                .assertNext(offer -> {
                    assertEquals("Tarifador-Delay", offer.pricerName());
                    assertEquals(new BigDecimal("1750000.00"), offer.premium());
                })
                .verifyComplete();
    }

    @Test
    void shouldCompleteWithoutNestedBlockCall() {
        QuotationRequest request = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("50000000"), CoverageType.TERCEROS_BASICO);
        Mono<BigDecimal> remoteRateMono = Mono.delay(Duration.ofMillis(20))
                .map(ignored -> new BigDecimal("0.042"));

        StepVerifier.create(module.quotationWithoutNestedBlock(request, remoteRateMono, EVAL_DATE))
                .assertNext(offer -> {
                    assertEquals("Tarifador-NoBlock", offer.pricerName());
                    assertEquals(new BigDecimal("2100000.00"), offer.premium());
                })
                .verifyComplete();
    }

    @Test
    void shouldCompleteReadingFileOnBoundedElasticWithoutBlockingOperationError() throws IOException {
        QuotationRequest request = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("50000000"), CoverageType.TERCEROS_BASICO);
        Path tempRate = Files.createTempFile("rate-", ".txt");
        Files.writeString(tempRate, "0.039");

        StepVerifier.create(module.quotationFromRateFile(request, tempRate, EVAL_DATE))
                .assertNext(offer -> {
                    assertEquals("Tarifador-Archivo", offer.pricerName());
                    assertEquals(new BigDecimal("1950000.00"), offer.premium());
                })
                .verifyComplete();
    }
}