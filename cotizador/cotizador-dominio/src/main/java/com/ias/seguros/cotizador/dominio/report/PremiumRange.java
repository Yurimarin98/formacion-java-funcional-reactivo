package com.ias.seguros.cotizador.dominio.report;

import java.math.BigDecimal;
import java.util.Optional;

public record PremiumRange(
        Optional<BigDecimal> minTotalPremium,
        Optional<BigDecimal> maxTotalPremium
) {
}
