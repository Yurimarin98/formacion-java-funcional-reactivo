package com.ias.seguros.cotizador.dominio.util;

import java.math.BigDecimal;
import java.util.Objects;

public class DomainRequire {
    private DomainRequire() {
    }

    public static <T> void notNull(T obj, String message) {
        Objects.requireNonNull(obj, message);
    }

    public static String notBlank(String value, String message) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(message);

        return value.trim();
    }

    public static void greaterThanZero(BigDecimal value, String message) {
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(message);
        }
    }
}
