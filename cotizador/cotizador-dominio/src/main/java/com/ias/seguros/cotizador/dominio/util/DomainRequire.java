package com.ias.seguros.cotizador.dominio.util;

import com.ias.seguros.cotizador.dominio.exception.BusinessRuleViolationException;
import com.ias.seguros.cotizador.dominio.exception.RequiredFieldException;

import java.math.BigDecimal;

public class DomainRequire {
    private DomainRequire() {
    }

    public static <T> void notNull(T obj, String message) {
        if (obj == null) throw new RequiredFieldException(message);
    }

    public static String notBlank(String value, String message) {
        if (value == null || value.isBlank()) throw new RequiredFieldException(message);

        return value.trim();
    }

    public static void greaterThanZero(BigDecimal value, String message) {
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleViolationException(message);
        }
    }
}
