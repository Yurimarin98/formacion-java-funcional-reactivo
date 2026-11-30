package com.ias.seguros.cotizador.dominio.model.vehicle;

import com.ias.seguros.cotizador.dominio.exception.BusinessRuleViolationException;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

public record Vehicle(
        String licencePlate,
        String brand,
        Integer model
) {
    public Vehicle {
        licencePlate = DomainRequire.notBlank(licencePlate, "La placa es obligatoria").toUpperCase();
        brand = DomainRequire.notBlank(brand, "La marca es obligatoria");
        model = validateModel(model);
    }

    private Integer validateModel(Integer value) {
        DomainRequire.notNull(value, "El modelo es obligatorio");

        if (value <= 0) throw new BusinessRuleViolationException("El modelo debe ser mayor a 0");

        return value;
    }
}
