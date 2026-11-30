package com.ias.seguros.cotizador.dominio.model.customer;

import com.ias.seguros.cotizador.dominio.exception.RequiredFieldException;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.EmailAddress;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {
    @Test
    @DisplayName("Should create customer when all attributes are valid")
    void shouldCreateCustomerWhenAllAttributesAreValid() {

        Customer client = new Customer(
                "CC-987654321",
                "John Doe",
                new EmailAddress("john.doe@test.com")
        );

        assertEquals("CC-987654321", client.identification());
        assertEquals("John Doe", client.fullName());
        assertEquals("john.doe@test.com", client.email().value());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    @DisplayName("Should reject customer when identification is blank")
    void shouldRejectInvalidIdentification(String invalidIdentification) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Customer(invalidIdentification, "John Doe", new EmailAddress("john.doe@test.com"))
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    @DisplayName("Should reject customer when name is blank")
    void shouldRejectInvalidFullName(String invalidFullName) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Customer("CC-987654321", invalidFullName, new EmailAddress("john.doe@test.com"))
        );
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject customer when email is null")
    void shouldTrowExceptionWhenEmailIsNull(EmailAddress invalidEmail) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Customer("CC-987654321", "John Doe", invalidEmail)
        );
    }
}