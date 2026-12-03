package com.ias.seguros.cotizador.dominio.report;

import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.Function;
import java.util.stream.Collector;

public class QuotationCollectors {
    private QuotationCollectors() {
    }

    public static <T> Collector<T, ?, BigDecimal> summingMoney(Function<T, BigDecimal> mapper) {
        DomainRequire.notNull(mapper, "La función extractora es obligatoria");

        return Collector.of(
                () -> new BigDecimal[]{BigDecimal.ZERO},
                (acc, item) -> acc[0] = acc[0].add(mapper.apply(item)),
                (left, right) -> {
                    left[0] = left[0].add(right[0]);
                    return left;
                },
                acc -> acc[0].setScale(2, RoundingMode.HALF_UP)
        );
    }
}
