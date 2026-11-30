package com.ias.seguros.cotizador.dominio.model.customer;

import com.ias.seguros.cotizador.dominio.model.customer.valueobject.EmailAddress;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

public record Customer(
        String identification,
        String fullName,
        EmailAddress email
) {
    public Customer {
        identification = DomainRequire.notBlank(identification, "La identificación es obligatoria");
        fullName = DomainRequire.notBlank(fullName, "El nombre es obligatorio");
        email = DomainRequire.notNull(email, "El correo es obligatorio");
    }
}
