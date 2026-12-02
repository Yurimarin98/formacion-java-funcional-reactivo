package com.ias.seguros.cotizador.dominio.model.customer;

import com.ias.seguros.cotizador.dominio.model.customer.valueobject.BirthdayDate;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.EmailAddress;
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
    private final EmailAddress email = new EmailAddress("john.doe@test.com");
    private final BirthdayDate birthdayDate = new BirthdayDate(LocalDate.of(1998, 8, 22));

    @Test
    void shouldCreateCustomerWhenAllAttributesAreValid() {
        Customer customer = new Customer(
                identification,
                fullName,
                email,
                birthdayDate
        );

        assertEquals(identification, customer.identification());
        assertEquals(fullName, customer.fullName());
        assertEquals(email, customer.email());
        assertEquals(birthdayDate, customer.birthdayDate());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    void shouldRejectInvalidIdentification(String invalidIdentification) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(invalidIdentification, fullName, email, birthdayDate)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    void shouldRejectInvalidFullName(String invalidFullName) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(identification, invalidFullName, email, birthdayDate)
        );
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenEmailIsNull(EmailAddress invalidEmail) {
        assertThrows(
                NullPointerException.class,
                () -> new Customer(identification, fullName, invalidEmail, birthdayDate)
        );
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowExceptionWhenBirthdayDateIsNull(BirthdayDate invalidBirthdayDate) {
        assertThrows(
                NullPointerException.class,
                () -> new Customer(identification, fullName, email, invalidBirthdayDate)
        );
    }

    @Test
    void shouldCalculateAgeWhenReferenceDateIsValid() {
        Customer customer = new Customer(
                identification,
                fullName,
                email,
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
                email,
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
                email,
                birthdayDate
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> customer.ageAt(LocalDate.of(1998, 8, 21))
        );
    }
}