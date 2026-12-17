package com.ias.seguros.cotizador.dominio.validation.quotationrequest;

import java.math.BigDecimal;

public record QuotationRequestPolicyLimits(
        int minDriverAge,
        int minVehicleModelYear,
        int maxVehicleAgeForFullCoverage,
        BigDecimal minCommercialValue,
        BigDecimal maxCommercialValue
) {
    public static final QuotationRequestPolicyLimits DEFAULT = new QuotationRequestPolicyLimits(
            18,
            1990,
            15,
            BigDecimal.ZERO,
            new BigDecimal("500000000")
    );
}
