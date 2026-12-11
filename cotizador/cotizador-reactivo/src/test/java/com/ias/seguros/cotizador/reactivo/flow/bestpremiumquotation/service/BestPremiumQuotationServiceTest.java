package com.ias.seguros.cotizador.reactivo.flow.bestpremiumquotation.service;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.reactivo.flow.bestpremiumquotation.BestPremiumQuotationService;
import com.ias.seguros.cotizador.reactivo.flow.bestpremiumquotation.in.rest.PricerPort;
import com.ias.seguros.cotizador.reactivo.flow.bestpremiumquotation.in.rest.SimulatedPricer;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BestPremiumQuotationServiceTest {
    @Test
    void shouldSelectLowestPremiumFromThreeParallelPricer() {
        PricerPort pricerA = new SimulatedPricer(
                "Tarifador-A",
                Duration.ofMillis(120),
                new BigDecimal("0.045")
        );
        PricerPort pricerB = new SimulatedPricer(
                "Tarifador-B",
                Duration.ofMillis(60),
                new BigDecimal("0.038")
        );
        PricerPort pricerC = new SimulatedPricer(
                "Tarifador-C",
                Duration.ofMillis(90),
                new BigDecimal("0.042")
        );

        CoverageType coverageType = CoverageType.TERCEROS_BASICO;
        Customer customer = new Customer(
                "123456789",
                "Ana Gómez",
                LocalDate.of(1990, 5, 10)
        );
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Mazda",
                Line.AUTOMOVILES,
                2022,
                new BigDecimal("80000000"),
                UsageType.PARTICULAR
        );

        BestPremiumQuotationService service = new BestPremiumQuotationService(pricerA, pricerB, pricerC);

        StepVerifier.withVirtualTime(()-> service.quotationBestPremium(customer, vehicle, coverageType))
                .thenAwait(Duration.ofMillis(150))
                .assertNext(
                        best -> {
                            assertEquals("Tarifador-B", best.pricerName());
                            assertEquals(new BigDecimal("1266160.00"), best.premium());
                        }
                )
                .verifyComplete();
    }

}