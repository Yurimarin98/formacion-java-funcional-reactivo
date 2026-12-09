package com.ias.seguros.cotizador.dominio.validation.quotation;

import java.math.BigDecimal;

public record QuotationPolicyLimits(
        int minDriverAge,
        int minVehicleModelYear,
        int maxVehicleAgeForFullCoverage,
        BigDecimal minCommercialValue,
        BigDecimal maxCommercialValue
) {
    public static final QuotationPolicyLimits DEFAULT = new QuotationPolicyLimits(
            18,
            1990,
            15,
            BigDecimal.ZERO,
            new BigDecimal("500000000")
    );
}
