package com.ias.seguros.cotizador.dominio.model.customer.valueobject;

import com.ias.seguros.cotizador.dominio.exception.BusinessRuleViolationException;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.util.function.Predicate;
import java.util.regex.Pattern;

public record EmailAddress(String value) {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final Predicate<String> MATCHES_PATTERN = val -> EMAIL_PATTERN.matcher(val).matches();

    public EmailAddress {
        DomainRequire.notBlank(value, "El correo es obligatorio");

        String sanitizedValue = value.trim().toLowerCase();

        if (!MATCHES_PATTERN.test(sanitizedValue)) {
            throw new BusinessRuleViolationException("Correo inválido");
        }

        value = sanitizedValue;
    }
}
