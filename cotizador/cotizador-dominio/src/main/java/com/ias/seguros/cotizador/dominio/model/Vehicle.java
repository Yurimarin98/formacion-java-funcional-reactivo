package com.ias.seguros.cotizador.dominio.model;

import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;

import java.math.BigDecimal;

public record Vehicle(
        String licensePlate,
        String brand,
        LineType line,
        Integer modelYear,
        BigDecimal comercialValue,
        UsageType usageType
) {
    public Vehicle {
        licensePlate = licensePlate == null ? "" : licensePlate;
        brand = brand == null ? "" : brand;
        line = line == null ? LineType.NO_ESPECIFICADO : line;
        modelYear = modelYear == null ? 0 : modelYear;
        comercialValue = comercialValue == null ? BigDecimal.ZERO : comercialValue;
        usageType = usageType == null ? UsageType.NO_ESPECIFICADO : usageType;
    }

    public Integer ageAt(Integer referenceYear) {
        if (modelYear <= 0 || referenceYear == null || referenceYear < modelYear) {
            return 0;
        }

        return referenceYear - modelYear;
    }
}
