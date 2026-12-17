package com.ias.seguros.cotizador.reactivo.practice.day3;

import com.ias.seguros.cotizador.dominio.model.Customer;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.Vehicle;

import java.time.LocalDate;

public record InputData(
        Customer customer,
        Vehicle vehicle,
        CoverageType coverageType,
        LocalDate evalDate
) {
}
