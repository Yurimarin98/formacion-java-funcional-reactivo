package com.ias.seguros.cotizador.dominio.model.customer;

import com.ias.seguros.cotizador.dominio.model.customer.valueobject.BirthdayDate;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.EmailAddress;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.time.LocalDate;
import java.time.Period;

public record Customer(
        String identification,
        String fullName,
        EmailAddress email,
        BirthdayDate birthdayDate,
        Integer age
) {
    public Customer {
        identification = DomainRequire.notBlank(identification, "La identificación es obligatoria");
        fullName = DomainRequire.notBlank(fullName, "El nombre es obligatorio");
        DomainRequire.notNull(email, "El correo es obligatorio");
        DomainRequire.notNull(birthdayDate, "La fecha de nacimiento es obligatoria");
        DomainRequire.notNull(age, "La edad es obligatorio");
    }

    public static Customer create(
            String identification,
            String fullName,
            EmailAddress email,
            BirthdayDate birthdayDate
    ) {
        Integer age = calculateAge(birthdayDate.value());

        return new Customer(
                identification,
                fullName,
                email,
                birthdayDate,
                age
        );
    }

    private static Integer calculateAge(LocalDate birthdayDate) {
        LocalDate dateNow = LocalDate.now();

        return Period.between(birthdayDate, dateNow).getYears();
    }
}
