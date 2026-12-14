package com.ias.seguros.cotizador.reactivo.flow.bestpremiumquotation;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.reactivo.in.rest.PremiumOffer;
import com.ias.seguros.cotizador.reactivo.in.rest.PricerPort;
import reactor.core.publisher.Mono;

import java.util.stream.Stream;

public class BestPremiumQuotationService {
    private final PricerPort pricerA;
    private final PricerPort pricerB;
    private final PricerPort pricerC;

    public BestPremiumQuotationService(PricerPort pricerA, PricerPort pricerB, PricerPort pricerC) {
        this.pricerA = pricerA;
        this.pricerB = pricerB;
        this.pricerC = pricerC;
    }

    public Mono<PremiumOffer> quotationBestPremium(Customer customer, Vehicle vehicle, CoverageType coverageType) {
        return Mono.defer(() -> {
            Mono<PremiumOffer> offerA = pricerA.quotation(customer, vehicle, coverageType);
            Mono<PremiumOffer> offerB = pricerB.quotation(customer, vehicle, coverageType);
            Mono<PremiumOffer> offerC = pricerC.quotation(customer, vehicle, coverageType);

            return Mono.zip(offerA, offerB, offerC)
                    .map(tuple -> Stream.of(tuple.getT1(), tuple.getT2(), tuple.getT3())
                            .min(PremiumOffer.BY_LOWEST_PREMIUM)
                            .orElseThrow());
        });
    }
}
