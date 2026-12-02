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
import java.security.UnresolvedPermission;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuoteTest {
    private final Customer customer = new Customer(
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
            new BigDecimal("80000000"),
            UsageType.COMERCIAL
    );

    private Quotation sampleQuotation() {
        return Quotation.create(
                customer,
                vehicle,
                CoverageType.TODO_RIESGO,
                new BigDecimal("0.025"),
                LocalDate.of(2026, 12, 2)
        );
    }

    @Test
    @DisplayName("Should create quotation when all business rules are satisfied")
    void shouldCreateQuotationWhenAllBusinessRulesAreSatisfied() {
        Quotation quotation = sampleQuotation();

        assertEquals(customer, quotation.customer());
        assertEquals(vehicle, quotation.vehicle());
        assertEquals(CoverageType.TODO_RIESGO, quotation.coverageType());
        assertEquals(new BigDecimal("2000000.00"), quotation.basePremium());
        assertEquals(new BigDecimal("2000000.00"), quotation.netPremium());
        assertEquals(new BigDecimal("2000000.00"), quotation.totalPremium());
        assertEquals(LocalDate.of(2026, 12, 2), quotation.date());
        assertEquals(LocalDate.of(2026, 12, 17), quotation.expirationDate());
        assertTrue(quotation.appliedRules().isEmpty());
    }

    @Test
    void shouldApplyPositiveRateAdjustment() {
        Quotation updated = sampleQuotation().applyRateAdjustment("RECARGO_EDAD", new BigDecimal("0.10"));

        assertEquals(new BigDecimal("2200000.00"), updated.netPremium());
        assertEquals(new BigDecimal("2200000.00"), updated.totalPremium());
        assertEquals(List.of("RECARGO_EDAD"), updated.appliedRules());
    }

    @Test
    void shouldApplyNegativeRateAdjustmentAsDiscount() {
        Quotation updated = sampleQuotation().applyRateAdjustment("DESCUENTO", new BigDecimal("-0.05"));

        assertEquals(new BigDecimal("1900000.00"), updated.netPremium());
        assertEquals(new BigDecimal("1900000.00"), updated.totalPremium());
        assertEquals(List.of("DESCUENTO"), updated.appliedRules());
    }

    @Test
    void shouldApplyMultiplierToNetAndTotalPremium() {
        Quotation updated = sampleQuotation().applyMultiplier("PERDIDA_TOTAL", new BigDecimal("0.60"));

        assertEquals(new BigDecimal("1200000.00"), updated.netPremium());
        assertEquals(new BigDecimal("1200000.00"), updated.totalPremium());
        assertEquals(List.of("PERDIDA_TOTAL"), updated.appliedRules());
    }

    @Test
    void shouldApplyVatOnlyToTalPremium(){
        Quotation updated = sampleQuotation().applyVat("IVA_19", new BigDecimal("0.19"));

        assertEquals(new BigDecimal("2000000.00"), updated.netPremium());
        assertEquals(new BigDecimal("2380000.00"), updated.totalPremium());
        assertEquals(List.of("IVA_19"), updated.appliedRules());
    }
}