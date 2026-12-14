package com.ias.seguros.cotizador.reactivo.in.rest;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import reactor.core.publisher.Mono;

public interface PricerPort {
    String name();
    Mono<PremiumOffer> quotation(Customer customer, Vehicle vehicle, CoverageType coverageType);
}
