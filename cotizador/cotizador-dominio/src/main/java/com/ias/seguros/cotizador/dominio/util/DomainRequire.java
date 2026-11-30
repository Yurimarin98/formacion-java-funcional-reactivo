package com.ias.seguros.cotizador.dominio.util;

import com.ias.seguros.cotizador.dominio.exception.RequiredFieldException;

public class DomainRequire {
    private DomainRequire() {
    }

    public static <T> T notNull(T obj, String message) {
        if (obj == null) throw new RequiredFieldException(message);

        return obj;
    }

    public static String notBlank(String value, String message) {
        if (value == null || value.isBlank()) throw new RequiredFieldException(message);

        return value.trim();
    }
}
