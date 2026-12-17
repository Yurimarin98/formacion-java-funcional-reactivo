package com.ias.seguros.cotizador.reactivo.in.rest;

import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

public interface PricerPort {
    String name();
    Mono<PremiumOffer> quotation(QuotationRequest request, LocalDate referenceDate);
}
