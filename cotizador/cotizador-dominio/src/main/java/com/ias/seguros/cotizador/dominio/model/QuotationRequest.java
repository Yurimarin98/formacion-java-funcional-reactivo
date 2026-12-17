package com.ias.seguros.cotizador.dominio.model;

import com.ias.seguros.cotizador.dominio.model.type.CoverageType;

public record QuotationRequest(
        Customer customer,
        Vehicle vehicle,
        CoverageType coverageType
) {
    public QuotationRequest {
        coverageType = coverageType == null ? CoverageType.NO_ESPECIFICADO : coverageType;
    }
}
