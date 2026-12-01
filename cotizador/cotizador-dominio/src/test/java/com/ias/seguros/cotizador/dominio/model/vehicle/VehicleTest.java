package com.ias.seguros.cotizador.dominio.model.vehicle;

import com.ias.seguros.cotizador.dominio.exception.RequiredFieldException;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.valueobject.ModelYear;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class VehicleTest {
    private final String licencePlate = "ABC123";
    private final String brand = "Toyota";
    private final Line line = Line.AUTOMOVILES;
    private final ModelYear modelYear = new ModelYear(2024);
    private final BigDecimal comercialValue = new BigDecimal(80000000);
    private final UsageType usageType = UsageType.PARTICULAR;

    @Test
    @DisplayName("Should create vehicle when all attributes are valid")
    void shouldCreateVehicleWhenAllAttributesAreValid() {

        Vehicle vehicle = new Vehicle(
                licencePlate,
                brand,
                line,
                modelYear,
                comercialValue,
                usageType

        );

        assertEquals(licencePlate, vehicle.licencePlate());
        assertEquals(brand, vehicle.brand());
        assertEquals(line, vehicle.line());
        assertEquals(modelYear, vehicle.modelYear());
        assertEquals(comercialValue, vehicle.comercialValue());
        assertEquals(usageType, vehicle.usageType());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    @DisplayName("Should reject customer when licence plate is blank")
    void shouldRejectInvalidLicencePlate(String invalidLicencePlate) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Vehicle(invalidLicencePlate, brand, line, modelYear, comercialValue, usageType)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    @DisplayName("Should reject vehicle when brand is blank")
    void shouldRejectInvalidBrand(String invalidBrand) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Vehicle(licencePlate, invalidBrand, line, modelYear, comercialValue, usageType)
        );
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject vehicle when line is null")
    void shouldRejectInvalidLine(Line invalidLine) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Vehicle(licencePlate, brand, invalidLine, modelYear, comercialValue, usageType)
        );
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject vehicle when model year is null")
    void shouldRejectInvalidModelYear(ModelYear invalidModelYear) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Vehicle(licencePlate, brand, line, invalidModelYear, comercialValue, usageType)
        );
    }
}