package com.ias.seguros.cotizador.reactivo.flow.bestpremiumquotation.service;

import com.ias.seguros.cotizador.dominio.model.Customer;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.Vehicle;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import com.ias.seguros.cotizador.reactivo.flow.bestpremiumquotation.BestPremiumQuotationService;
import com.ias.seguros.cotizador.reactivo.in.rest.PricerPort;
import com.ias.seguros.cotizador.reactivo.in.rest.SimulatedPricer;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BestPremiumQuotationServiceTest {
    private final LocalDate EVAL_DATE = LocalDate.of(2026,12,17);

    private QuotationRequest buildQuotationRequest(LocalDate birthDate, BigDecimal commercialValue, CoverageType coverage) {
        var customer = new Customer("123456789", "Ana Gómez", birthDate);
        var vehicle = new Vehicle("ABC123", "Mazda", LineType.AUTOMOVILES, 2022, commercialValue, UsageType.PARTICULAR);
        return new QuotationRequest(customer, vehicle, coverage);
    }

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

        QuotationRequest request = buildQuotationRequest(
                LocalDate.of(1990, 5, 10),
                new BigDecimal("80000000"),
                CoverageType.TERCEROS_BASICO
        );

        BestPremiumQuotationService service = new BestPremiumQuotationService(pricerA, pricerB, pricerC);

        StepVerifier.withVirtualTime(()-> service.quotationBestPremium(request, EVAL_DATE))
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