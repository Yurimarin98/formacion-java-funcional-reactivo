package com.ias.seguros.cotizador.dominio.validation.quotation;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

public record QuotationSummary(
        Quotation quotation,
        String describe
) {
    public QuotationSummary {
        DomainRequire.notNull(quotation, "La cotización es obligatoria");
        DomainRequire.notBlank(describe, "La descripción es obligatoria");
    }
}
