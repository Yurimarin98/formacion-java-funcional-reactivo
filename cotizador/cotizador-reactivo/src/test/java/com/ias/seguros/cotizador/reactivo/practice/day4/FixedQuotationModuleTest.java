package com.ias.seguros.cotizador.reactivo.practice.day4;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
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
    private final CoverageType coverageType = CoverageType.TERCEROS_BASICO;
    private final LocalDate date = LocalDate.of(2026, 12, 15);
    private final Customer customer = new Customer(
            "123456789",
            "Ana Gómez",
            LocalDate.of(1990, 5, 10)
    );
    private final Vehicle vehicle = new Vehicle(
            "ABC123",
            "Mazda",
            Line.AUTOMOVILES,
            2022,
            new BigDecimal("50000000"),
            UsageType.PARTICULAR
    );

    private final FixedQuotationModule module = new FixedQuotationModule();

    @BeforeAll
    static void installBlockHound() {
        BlockHound.install();
    }

    @Test
    void shouldCompleteWithDelayWithoutBlockingOperationError() {
        StepVerifier.create(module.quotationWithDelay(customer, vehicle, coverageType, date))
                .assertNext(offer -> {
                    assertEquals("Tarifador-Delay", offer.pricerName());
                    assertEquals(new BigDecimal("1750000.00"), offer.premium());
                })
                .verifyComplete();
    }

    @Test
    void shouldCompleteWithoutNestedBlockCall() {
        Mono<BigDecimal> remoteRateMono = Mono.delay(Duration.ofMillis(20))
                .map(ignored -> new BigDecimal("0.042"));

        StepVerifier.create(module.quotationWithoutNestedBlock(customer, vehicle, coverageType, date, remoteRateMono))
                .assertNext(offer -> {
                    assertEquals("Tarifador-NoBlock", offer.pricerName());
                    assertEquals(new BigDecimal("2100000.00"), offer.premium());
                })
                .verifyComplete();
    }

    @Test
    void shouldCompleteReadingFileOnBoundedElasticWithoutBlockingOperationError() throws IOException {
        Path tempRate = Files.createTempFile("rate-", ".txt");
        Files.writeString(tempRate, "0.039");

        StepVerifier.create(module.quotationFromRateFile(customer, vehicle, coverageType, date, tempRate))
                .assertNext(offer -> {
                    assertEquals("Tarifador-Archivo", offer.pricerName());
                    assertEquals(new BigDecimal("1950000.00"), offer.premium());
                })
                .verifyComplete();
    }
}