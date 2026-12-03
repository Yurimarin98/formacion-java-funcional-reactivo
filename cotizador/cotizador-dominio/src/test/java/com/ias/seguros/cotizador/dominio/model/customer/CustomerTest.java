package com.ias.seguros.cotizador.dominio.model.customer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {
    private final String identification = "CC-987654321";
    private final String fullName = "John Doe";
    private final LocalDate birthdayDate = LocalDate.of(1998, 8, 22);

    @Test
    void shouldCreateCustomerWhenAllAttributesAreValid() {
        Customer customer = new Customer(
                identification,
                fullName,
                birthdayDate
        );

        assertEquals(identification, customer.identification());
        assertEquals(fullName, customer.fullName());
        assertEquals(birthdayDate, customer.birthdayDate());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    void shouldRejectInvalidIdentification(String invalidIdentification) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(invalidIdentification, fullName, birthdayDate)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    void shouldRejectInvalidFullName(String invalidFullName) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(identification, invalidFullName, birthdayDate)
        );
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenBirthdayDateIsNull(LocalDate invalidBirthdayDate) {
        assertThrows(
                NullPointerException.class,
                () -> new Customer(identification, fullName, invalidBirthdayDate)
        );
    }

    @Test
    void shouldCalculateAgeWhenReferenceDateIsValid() {
        Customer customer = new Customer(
                identification,
                fullName,
                birthdayDate
        );

        int age = customer.ageAt(LocalDate.of(2026, 12, 2));

        assertEquals(28, age);
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenReferenceDateIsNullInAgeCalculation(LocalDate invalidReferenceDate) {
        Customer customer = new Customer(
                identification,
                fullName,
                birthdayDate
        );

        assertThrows(
                NullPointerException.class,
                () -> customer.ageAt(invalidReferenceDate)
        );
    }

    @Test
    void shouldThrowExceptionWhenReferenceDateIsBeforeBirthdayDate() {
        Customer customer = new Customer(
                identification,
                fullName,
                birthdayDate
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> customer.ageAt(LocalDate.of(1998, 8, 21))
        );
    }
}