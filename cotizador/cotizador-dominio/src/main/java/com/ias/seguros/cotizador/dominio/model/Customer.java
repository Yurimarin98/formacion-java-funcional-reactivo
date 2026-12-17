package com.ias.seguros.cotizador.dominio.model;

import java.time.LocalDate;
import java.time.Period;

public record Customer(
        String identification,
        String fullName,
        LocalDate birthdayDate
) {
    public Customer {
        identification = identification == null ? "" : identification.trim().toUpperCase();
        fullName = fullName == null ? "" : fullName.trim();
    }

    public int ageAt(LocalDate referenceDate) {
        if (birthdayDate == null || referenceDate==null || birthdayDate.isAfter(referenceDate)) {
            return 0;
        }

        return Period.between(birthdayDate, referenceDate).getYears();
    }
}
