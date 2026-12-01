package com.ias.seguros.cotizador.dominio.model.quotation;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.BirthdayDate;
import com.ias.seguros.cotizador.dominio.model.customer.valueobject.EmailAddress;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.valueobject.ModelYear;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class QuoteTest {
    private final Customer customer = Customer.create(
            "CC-987654321",
            "John Doe",
            new EmailAddress("john.doe@test.com"),
            new BirthdayDate(LocalDate.of(1998, 8, 22))
    );
    private final Vehicle vehicle = new Vehicle(
            "ABC123",
            "Toyota",
            Line.AUTOMOVILES,
            new ModelYear(2024),
            new BigDecimal(80000000),
            UsageType.COMERCIAL
    );
    private CoverageType coverageType = CoverageType.TODO_RIESGO;
    private BigDecimal basePremium = new BigDecimal("2800000.00");
    private LocalDate date = LocalDate.now();
    private LocalDate expirationDate = date.plusDays(15);

    @Test
    @DisplayName("Should create quotation when all business rules are satisfied")
    void shouldCreateQuotationWhenAllBusinessRulesAreSatisfied() {
        Quotation quotation = Quotation.create(
                customer,
                vehicle,
                coverageType
        );

        assertEquals(customer, quotation.customer());
        assertEquals(vehicle, quotation.vehicle());
        assertEquals(coverageType, quotation.coverageType());
        assertEquals(basePremium, quotation.basePremium());
        assertEquals(basePremium, quotation.netPremium());
        assertEquals(basePremium, quotation.totalPremium());
        assertNotNull(quotation.date());
        assertNotNull(quotation.expirationDate());
        assertTrue(quotation.appliedRules().isEmpty());
    }
}