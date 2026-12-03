package com.ias.seguros.cotizador.dominio.report;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotationCollectorsTest {
    @Test
    void shouldSumMoneyAccuratelyUsingCustomCollector() {
        var values = List.of(new BigDecimal("100.125"), new BigDecimal("200.125"));

        BigDecimal total = values.stream().collect(QuotationCollectors.summingMoney(v -> v));

        assertEquals(new BigDecimal("300.25"), total);
    }
}