package com.ias.seguros.cotizador.dominio.model.customer;

import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.time.LocalDate;
import java.time.Period;

public record Customer(
        String identification,
        String fullName,
        LocalDate birthdayDate
) {
    public Customer {
        identification = DomainRequire.notBlank(identification, "La identificación es obligatoria");
        fullName = DomainRequire.notBlank(fullName, "El nombre es obligatorio");
        DomainRequire.notNull(birthdayDate, "La fecha de nacimiento es obligatoria");
    }

    public int ageAt(LocalDate referenceDate) {
        DomainRequire.notNull(referenceDate, "La fecha de referencia es obligatoria");

        if (referenceDate.isBefore(birthdayDate)) {
            throw new IllegalArgumentException("La fecha de referencia no puede ser anterior a la fecha de nacimiento");
        }

        return Period.between(birthdayDate, referenceDate).getYears();
    }
}
