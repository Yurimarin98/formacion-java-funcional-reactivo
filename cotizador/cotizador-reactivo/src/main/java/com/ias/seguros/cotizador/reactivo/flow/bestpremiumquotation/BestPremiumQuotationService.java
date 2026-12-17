package com.ias.seguros.cotizador.reactivo.flow.bestpremiumquotation;

import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.reactivo.in.rest.PremiumOffer;
import com.ias.seguros.cotizador.reactivo.in.rest.PricerPort;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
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

    public Mono<PremiumOffer> quotationBestPremium(QuotationRequest request, LocalDate referenceDate) {
        return Mono.defer(() -> {
            Mono<PremiumOffer> offerA = pricerA.quotation(request, referenceDate);
            Mono<PremiumOffer> offerB = pricerB.quotation(request, referenceDate);
            Mono<PremiumOffer> offerC = pricerC.quotation(request, referenceDate);

            return Mono.zip(offerA, offerB, offerC)
                    .map(tuple -> Stream.of(tuple.getT1(), tuple.getT2(), tuple.getT3())
                            .min(PremiumOffer.BY_LOWEST_PREMIUM)
                            .orElseThrow());
        });
    }
}
