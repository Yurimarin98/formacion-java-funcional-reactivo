package com.ias.seguros.cotizador.dominio.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {
    @Test
    void shouldCreateCustomerWhenAllAttributesAreValid() {
        Customer customer = new Customer(
                "  cc-987654321  ",
                " Ana María López  ",
                LocalDate.of(1998, 8, 22)
        );

        assertEquals("CC-987654321", customer.identification());
        assertEquals("Ana María López", customer.fullName());
        assertEquals(LocalDate.of(1998, 8, 22), customer.birthdayDate());
    }

    @Test
    void shouldHandleNullFieldsSafelyWithoutThrowingControlFlowException() {
        Customer customer = new Customer(
                null,
                null,
                null
        );

        assertNotNull(customer);
        assertEquals("", customer.identification());
        assertEquals("", customer.fullName());
        assertNull(customer.birthdayDate());
    }

    @Test
    void shouldCalculateAgeWhenReferenceDateIsValid() {
        Customer customer = new Customer(
                "CC-987654321",
                "John Doe",
                LocalDate.of(1998, 8, 22)
        );

        int age = customer.ageAt(LocalDate.of(2026, 12, 2));

        assertEquals(28, age);
    }
}