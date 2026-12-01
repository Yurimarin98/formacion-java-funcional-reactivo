package com.ias.seguros.cotizador.dominio.model.quotation.type;

import java.math.BigDecimal;

public enum CoverageType {
    TODO_RIESGO(new BigDecimal("1.00")),
    PERDIDA_TOTAL(new BigDecimal("0.60")),
    TERCEROS_BASICO(new BigDecimal("0.35"));

    private final BigDecimal factor;

    CoverageType(BigDecimal factor) {
        this.factor = factor;
    }

    public BigDecimal factor() {
        return factor;
    }
}
