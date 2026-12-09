package com.ias.seguros.cotizador.dominio.model.vehicle;

import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.math.BigDecimal;

public record Vehicle(
        String licensePlate,
        String brand,
        Line line,
        Integer modelYear,
        BigDecimal comercialValue,
        UsageType usageType
) {
    public Vehicle {
        licensePlate = DomainRequire.trimOrNull(licensePlate).toUpperCase();
        brand = DomainRequire.trimOrNull(brand);
    }

    public int ageAt(int referenceYear) {
        if (referenceYear < modelYear) {
            throw new IllegalArgumentException("La año de referencia no puede ser anterior a la año del modelo del vehiculo");
        }

        return referenceYear - modelYear;
    }
}
