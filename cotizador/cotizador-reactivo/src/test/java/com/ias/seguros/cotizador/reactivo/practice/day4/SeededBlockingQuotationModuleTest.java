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
import reactor.blockhound.BlockingOperationError;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;

class SeededBlockingQuotationModuleTest {
    private final SeededBlockingQuotationModule module = new SeededBlockingQuotationModule();
    private final LocalDate EVAL_DATE = LocalDate.of(2026, 12, 15);

    private QuotationRequest buildQuotationRequest(LocalDate birthDate, BigDecimal commercialValue, CoverageType coverage) {
        Customer customer = new Customer("123456789", "Ana Gómez", birthDate);
        Vehicle vehicle = new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2022, commercialValue, UsageType.PARTICULAR);
        return new QuotationRequest(customer, vehicle, coverage);
    }

    @BeforeAll
    static void installBlockHound() {
        System.out.println("Hilo antes de BlockHound.install(): " + Thread.currentThread().getName());
        try {
            BlockHound.install();
            System.out.println("BlockHound.install() completó sin lanzar excepciones");
        } catch (Throwable t) {
            System.out.println("Error al instalar BlockHound: " + t);
            t.printStackTrace();
        }
    }

    @Test
    void shouldDetectBlockingSleep() {
        QuotationRequest request = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);
        BigDecimal BASE_RATE = SurchargeRuleEngine.DEFAULT_BASE_RATE;

        StepVerifier.create(module.quotationWithSleep(request, BASE_RATE, EVAL_DATE))
                .expectError(BlockingOperationError.class)
                .verify(Duration.ofSeconds(3));
    }

    @Test
    void shouldDetectNestedBlockCall() {
        QuotationRequest request = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);
        Mono<BigDecimal> rateMono = Mono.delay(Duration.ofMillis(20))
                .map(ignored -> new BigDecimal("0.042"));

        StepVerifier.create(module.quotationWithNestedBlock(request, rateMono, EVAL_DATE))
                .expectError(IllegalStateException.class)
                .verify(Duration.ofSeconds(3));
    }

    @Test
    void shouldDetectBlockingStreamRead() throws IOException {
        QuotationRequest request = buildQuotationRequest(LocalDate.of(1990, 5, 10), new BigDecimal("80000000"), CoverageType.TERCEROS_BASICO);
        Path tempRate = Files.createTempFile("rate-", ".txt");
        Files.writeString(tempRate, "0.039");

        StepVerifier.create(module.quotationFromRateFile(request, tempRate, EVAL_DATE))
                .expectError(BlockingOperationError.class)
                .verify(Duration.ofSeconds(3));
    }

}