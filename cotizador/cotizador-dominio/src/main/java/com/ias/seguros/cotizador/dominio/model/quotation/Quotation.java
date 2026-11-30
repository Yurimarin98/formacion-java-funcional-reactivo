package com.ias.seguros.cotizador.dominio.model.quotation;

import com.ias.seguros.cotizador.dominio.exception.BusinessRuleViolationException;
import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Quotation(
        String number,
        Customer client,
        Vehicle vehicle,
        BigDecimal insuredValue,
        LocalDate date
) {
    public Quotation {
        number = DomainRequire.notBlank(number, "El número es obligatorio");
        client = DomainRequire.notNull(client, "El cliente es obligatorio");
        vehicle = DomainRequire.notNull(vehicle, "El vehiculo es obligatorio");
        insuredValue = validateInsuredValue(insuredValue);
        date = DomainRequire.notNull(date, "La fecha es obligatoria");
    }

    private BigDecimal validateInsuredValue(BigDecimal value) {
        DomainRequire.notNull(value, "El valor asegurado es obligatorio");

        if (value.compareTo(BigDecimal.ZERO) <= 0) throw new BusinessRuleViolationException("El valor asegurado debe ser mayor a 0");

        return value;
    }
}
