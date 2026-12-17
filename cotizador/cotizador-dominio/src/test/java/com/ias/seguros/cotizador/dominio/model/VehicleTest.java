package com.ias.seguros.cotizador.dominio.model;

import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {
    @Test
    void shouldCreateVehicleWhenAllAttributesAreValid() {
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Toyota",
                LineType.AUTOMOVILES,
                2024,
                new BigDecimal(80000000),
                UsageType.PARTICULAR
        );

        assertEquals("ABC123", vehicle.licensePlate());
        assertEquals("Toyota", vehicle.brand());
        assertEquals(LineType.AUTOMOVILES, vehicle.line());
        assertEquals(2024, vehicle.modelYear());
        assertEquals(new BigDecimal(80000000), vehicle.comercialValue());
        assertEquals(UsageType.PARTICULAR, vehicle.usageType());
    }

    @Test
    void shouldHandleNullFieldsSafelyWithoutThrowingControlFlowException() {
        Vehicle vehicle = new Vehicle(
                null,
                null,
                null,
                null,
                null,
                null
        );

        assertNotNull(vehicle);
        assertEquals("", vehicle.licensePlate());
        assertEquals("", vehicle.brand());
        assertEquals(LineType.NO_ESPECIFICADO, vehicle.line());
        assertEquals(0, vehicle.modelYear());
        assertEquals(BigDecimal.ZERO, vehicle.comercialValue());
        assertEquals(UsageType.NO_ESPECIFICADO, vehicle.usageType());
        assertEquals(UsageType.NO_ESPECIFICADO, vehicle.usageType());
    }
}