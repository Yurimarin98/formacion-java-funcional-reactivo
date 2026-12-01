package com.ias.seguros.cotizador.dominio.model.customer.valueobject;

import com.ias.seguros.cotizador.dominio.exception.BusinessRuleViolationException;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.time.LocalDate;
import java.time.Period;

public record BirthdayDate(LocalDate value) {
    private static final int MIN_AGE = 18;

    public BirthdayDate {
        DomainRequire.notNull(value, "La fecha de nacimiento es obligatoria");

        LocalDate today = LocalDate.now();
        if (value.isAfter(today)) {
            throw new BusinessRuleViolationException("La fecha de nacimiento no debe ser futura");
        }

        int age = Period.between(value, today).getYears();
        if (age < MIN_AGE) {
            throw new BusinessRuleViolationException("El cliente debe ser mayor de edad");
        }
    }
}
