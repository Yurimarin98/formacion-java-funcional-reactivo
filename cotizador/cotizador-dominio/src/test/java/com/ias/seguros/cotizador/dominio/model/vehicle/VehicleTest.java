package com.ias.seguros.cotizador.dominio.model.vehicle;

import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {
    @Test
    @DisplayName("Should create vehicle when all attributes are valid")
    void shouldCreateVehicleWhenAllAttributesAreValid() {

        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Toyota",
                Line.AUTOMOVILES,
                2024,
                new BigDecimal(80000000),
                UsageType.PARTICULAR
        );

        assertEquals("ABC123", vehicle.licensePlate());
        assertEquals("Toyota", vehicle.brand());
        assertEquals(Line.AUTOMOVILES, vehicle.line());
        assertEquals(2024, vehicle.modelYear());
        assertEquals(new BigDecimal(80000000), vehicle.comercialValue());
        assertEquals(UsageType.PARTICULAR, vehicle.usageType());
    }
}