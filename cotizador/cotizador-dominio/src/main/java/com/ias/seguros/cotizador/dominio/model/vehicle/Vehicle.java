package com.ias.seguros.cotizador.dominio.model.vehicle;

import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.math.BigDecimal;

public record Vehicle(
        String licencePlate,
        String brand,
        Line line,
        Integer modelYear,
        BigDecimal comercialValue,
        UsageType usageType
) {
    public Vehicle {
        licencePlate = DomainRequire.notBlank(licencePlate, "La placa es obligatoria").toUpperCase();
        brand = DomainRequire.notBlank(brand, "La marca es obligatoria");
        DomainRequire.notNull(line, "La línea es obligatoria");
        validateModelYear(modelYear);
        validateComercialValue(comercialValue);
    }

    public int ageAt(int referenceYear) {
        if (referenceYear < modelYear) {
            throw new IllegalArgumentException("La año de referencia no puede ser anterior a la año del modelo del vehiculo");
        }

        return referenceYear - modelYear;
    }

    private void validateModelYear(Integer value) {
        DomainRequire.notNull(value, "El modelo es obligatorio");
        DomainRequire.greaterThanZero(value, "El modelo debe ser mayor a 0");
    }

    private void validateComercialValue(BigDecimal value) {
        DomainRequire.notNull(value, "El valor comercial es obligatorio");
        DomainRequire.greaterThanZero(value, "El valor comercial debe ser mayor a 0");
    }
}
