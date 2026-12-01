package com.ias.seguros.cotizador.dominio.model.customer;

import com.ias.seguros.cotizador.dominio.exception.RequiredFieldException;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.BirthdayDate;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.EmailAddress;
import org.junit.jupiter.api.DisplayName;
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
    private final Integer age = 28;

    @Test
    @DisplayName("Should create customer when all attributes are valid")
    void shouldCreateCustomerWhenAllAttributesAreValid() {

        Customer customer = Customer.create(
                identification,
                fullName,
                email,
                birthdayDate
        );

        assertEquals(identification, customer.identification());
        assertEquals(fullName, customer.fullName());
        assertEquals(email, customer.email());
        assertEquals(birthdayDate, customer.birthdayDate());
        assertNotNull(customer.age());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    @DisplayName("Should reject customer when identification is blank")
    void shouldRejectInvalidIdentification(String invalidIdentification) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Customer(invalidIdentification, fullName, email, birthdayDate, age)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    @DisplayName("Should reject customer when name is blank")
    void shouldRejectInvalidFullName(String invalidFullName) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Customer(identification, invalidFullName, email, birthdayDate, age)
        );
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject customer when email is null")
    void shouldTrowExceptionWhenEmailIsNull(EmailAddress invalidEmail) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Customer(identification, fullName, invalidEmail, birthdayDate, age)
        );
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject customer when birthday date is null")
    void shouldTrowExceptionWhenBirthdayDateIsNull(BirthdayDate invalidBirthdayDate) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Customer(identification, fullName, email, invalidBirthdayDate, age)
        );
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject customer when age is null")
    void shouldTrowExceptionWhenAgeIsNull(Integer invalidAge) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Customer(identification, fullName, email, birthdayDate, invalidAge)
        );
    }
}