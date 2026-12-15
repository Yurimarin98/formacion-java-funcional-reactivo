package com.ias.seguros.cotizador.reactivo.practice.day4;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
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
            new BigDecimal("80000000"),
            UsageType.PARTICULAR
    );

    private final SeededBlockingQuotationModule module = new SeededBlockingQuotationModule();

    @BeforeAll
    static void installBlockHound() {
        System.out.println("Hilo antes de BlockHound.install(): "+ Thread.currentThread().getName());
        try {
            BlockHound.install();
            System.out.println("BlockHound.install() completó sin lanzar excepciones");
        } catch (Throwable t) {
            System.out.println("Error al instalar BlockHound: "+t);
            t.printStackTrace();
        }
    }

    @Test
    void shouldDetectBlockingSleep() {
        StepVerifier.create(module.quotationWithSleep(customer, vehicle, coverageType, date))
                .expectError(BlockingOperationError.class)
                .verify(Duration.ofSeconds(3));
    }

    @Test
    void shouldDetectNestedBlockCall() {
        Mono<BigDecimal> rateMono = Mono.delay(Duration.ofMillis(20))
                .map(ignored -> new BigDecimal("0.042"));

        StepVerifier.create(module.quotationWithNestedBlock(customer, vehicle, coverageType, date, rateMono))
                .expectError(IllegalStateException.class)
                .verify(Duration.ofSeconds(3));
    }

    @Test
    void shouldDetectBlockingStreamRead() throws IOException {
        Path tempRate = Files.createTempFile("rate-", ".txt");
        Files.writeString(tempRate, "0.039");

        StepVerifier.create(module.quotationFromRateFile(customer, vehicle, coverageType, date, tempRate))
                .expectError(BlockingOperationError.class)
                .verify(Duration.ofSeconds(3));
    }

}