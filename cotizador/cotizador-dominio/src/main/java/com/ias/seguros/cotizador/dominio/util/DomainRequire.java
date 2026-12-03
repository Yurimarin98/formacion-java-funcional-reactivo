package com.ias.seguros.cotizador.dominio.util;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

public class DomainRequire {
    private static final Map<Class<?>, Predicate<Object>> GREATER_THAN_ZERO_RULES = Map.of(
            BigDecimal.class, val -> ((BigDecimal) val).compareTo(BigDecimal.ZERO) > 0,
            Integer.class, val -> (Integer) val > 0
    );

    private DomainRequire() {
    }

    public static <T> void notNull(T obj, String message) {
        Objects.requireNonNull(obj, message);
    }

    public static String notBlank(String value, String message) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(message);

        return value.trim();
    }

    public static <T> void greaterThanZero(T value, String message) {
        boolean isValid = Optional.ofNullable(value)
                .map(v -> GREATER_THAN_ZERO_RULES.getOrDefault(v.getClass(), x -> false).test(v))
                .orElse(false);

        if (!isValid) {
            throw new IllegalArgumentException(message);
        }
    }
}
