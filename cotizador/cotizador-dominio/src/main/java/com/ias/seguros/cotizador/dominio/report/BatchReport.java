package com.ias.seguros.cotizador.dominio.report;

import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.math.BigDecimal;
import java.util.Map;

public record BatchReport(
        int totalProcessed,
        int approvedCount,
        int rejectedCount,
        Map<CoverageType, BigDecimal> totalPremiumByCoverage,
        PremiumRange premiumRange
) {
    public BatchReport {
        DomainRequire.notNull(totalPremiumByCoverage, "El mapa por cobertura es obligatorio");
        DomainRequire.notNull(premiumRange, "El rango de primas es obligatorio");
        totalPremiumByCoverage = Map.copyOf(totalPremiumByCoverage);
    }
}
