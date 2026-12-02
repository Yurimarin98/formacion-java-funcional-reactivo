package com.ias.seguros.cotizador.dominio.model.vehicle;

import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.valueobject.ModelYear;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;

public record Vehicle(
        String licencePlate,
        String brand,
        Line line,
        ModelYear modelYear,
        BigDecimal comercialValue,
        UsageType usageType
) {
    public Vehicle {
        licencePlate = DomainRequire.notBlank(licencePlate, "La placa es obligatoria").toUpperCase();
        brand = DomainRequire.notBlank(brand, "La marca es obligatoria");
        DomainRequire.notNull(line, "La línea es obligatoria");
        DomainRequire.notNull(modelYear, "El modelo es obligatorio");
        DomainRequire.greaterThanZero(comercialValue, "El valor comercial debe ser mayor a 0");
    }

    public int ageAt(int referenceYear) {
        if (referenceYear < modelYear.value()) {
            throw new IllegalArgumentException("La año de referencia no puede ser anterior a la año del modelo del vehiculo");
        }

        return referenceYear - modelYear.value();
    }
}
