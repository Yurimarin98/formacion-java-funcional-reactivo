package com.ias.seguros.cotizador.dominio.model.vehicle;

import com.ias.seguros.cotizador.dominio.exception.BusinessRuleViolationException;
import com.ias.seguros.cotizador.dominio.exception.RequiredFieldException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {
    @Test
    @DisplayName("Should create vehicle when all attributes are valid")
    void shouldCreateVehicleWhenAllAttributesAreValid() {

        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Toyota",
                2024
        );

        assertEquals("ABC123", vehicle.licencePlate());
        assertEquals("Toyota", vehicle.brand());
        assertEquals(2024, vehicle.model());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    @DisplayName("Should reject customer when licence plate is blank")
    void shouldRejectInvalidLicencePlate(String invalidLicencePlate) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Vehicle(invalidLicencePlate, "Toyota", 2024)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    @DisplayName("Should reject vehicle when brand is blank")
    void shouldRejectInvalidBrand(String invalidBrand) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Vehicle("ABC123", invalidBrand, 2024)
        );
    }

    @Test
    @DisplayName("Should reject vehicle when model year is below minimum allowed")
    void shouldRejectVehicleWhenModelYearIsBelowMinimumAllowed() {
        assertThrows(
                BusinessRuleViolationException.class,
                () -> new Vehicle("ABC123", "Toyota", -1)
        );
    }
}