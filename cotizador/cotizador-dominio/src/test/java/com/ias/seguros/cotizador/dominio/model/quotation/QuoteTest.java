package com.ias.seguros.cotizador.dominio.model.quotation;

import com.ias.seguros.cotizador.dominio.exception.BusinessRuleViolationException;
import com.ias.seguros.cotizador.dominio.exception.RequiredFieldException;
import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.EmailAddress;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class QuoteTest {
    private final Customer cliente = new Customer(
            "CC-987654321",
            "John Doe",
            new EmailAddress("john.doe@test.com")
    );

    private final Vehicle vehicle = new Vehicle(
            "ABC123",
            "Toyota",
            2024
    );

    @Test
    @DisplayName("Should create quotation when all business rules are satisfied")
    void shouldCreateQuotationWhenAllBusinessRulesAreSatisfied() {
        Quotation quotation = new Quotation(
                "QT-2025-001",
                cliente,
                vehicle,
                BigDecimal.valueOf(85_000_000),
                LocalDate.of(2025, 1, 15)
        );

        assertEquals("QT-2025-001", quotation.number());
        assertEquals(cliente, quotation.client());
        assertEquals(vehicle, quotation.vehicle());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\n", "\t"})
    @DisplayName("Should reject quotation when quotation number is invalid")
    void shouldRejectInvalidNumber(String invalidNumber) {
        assertThrows(
                RequiredFieldException.class,
                () -> new Quotation(
                        invalidNumber,
                        cliente,
                        vehicle,
                        BigDecimal.valueOf(85_000_000),
                        LocalDate.now()
                )
        );
    }

    @Test
    @DisplayName("Should reject quotation when insured value is zero")
    void shouldRejectQuotationWhenInsuredValueIsZero() {
        assertThrows(
                BusinessRuleViolationException.class,
                () -> new Quotation(
                        "QT-2025-001",
                        cliente,
                        vehicle,
                        BigDecimal.ZERO,
                        LocalDate.now()
                )
        );
    }

    @Test
    @DisplayName("Should reject quotation when insured value is negative")
    void shouldRejectQuotationWhenInsuredValueIsNegative() {
        assertThrows(
                BusinessRuleViolationException.class,
                () -> new Quotation(
                        "QT-2025-001",
                        cliente,
                        vehicle,
                        BigDecimal.valueOf(-1),
                        LocalDate.now()
                )
        );
    }
}