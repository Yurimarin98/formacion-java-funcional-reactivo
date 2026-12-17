package com.ias.seguros.cotizador.dominio.model;

import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotationTest {
    private Quotation sampleQuotation() {
        return Quotation.initial(
                new QuotationRequest(
                        new Customer(
                                "  cc-987654321  ",
                                " Ana María López  ",
                                LocalDate.of(1998, 8, 22)
                        ),
                        new Vehicle(
                                "ABC123",
                                "Toyota",
                                LineType.AUTOMOVILES,
                                2024,
                                new BigDecimal("80000000"),
                                UsageType.PARTICULAR
                        ),
                        CoverageType.TERCEROS_BASICO
                ),
                new BigDecimal("0.025"),
                LocalDate.of(2026, 12, 2)
        );
    }

    @Test
    void shouldCreateQuotationWhenAllBusinessRulesAreSatisfied() {
        Quotation quotation = sampleQuotation();

        assertNotNull(quotation.customer());
        assertEquals("CC-987654321", quotation.customer().identification());
        assertEquals("Ana María López", quotation.customer().fullName());
        assertEquals(LocalDate.of(1998, 8, 22), quotation.customer().birthdayDate());
        assertNotNull(quotation.vehicle());
        assertEquals("ABC123", quotation.vehicle().licensePlate());
        assertEquals("Toyota", quotation.vehicle().brand());
        assertEquals(LineType.AUTOMOVILES, quotation.vehicle().line());
        assertEquals(2024, quotation.vehicle().modelYear());
        assertEquals(new BigDecimal(80000000), quotation.vehicle().comercialValue());
        assertEquals(UsageType.PARTICULAR, quotation.vehicle().usageType());
        assertEquals(CoverageType.TERCEROS_BASICO, quotation.coverageType());
        assertEquals(new BigDecimal("2000000.00"), quotation.basePremium());
        assertEquals(new BigDecimal("2000000.00"), quotation.netPremium());
        assertEquals(new BigDecimal("2000000.00"), quotation.totalPremium());
        assertEquals(LocalDate.of(2026, 12, 2), quotation.date());
        assertEquals(LocalDate.of(2026, 12, 17), quotation.expirationDate());
        assertEquals(List.of("TASA_BASE"), quotation.appliedRules());
    }

    @Test
    void shouldApplyPositiveRateAdjustment() {
        Quotation updated = sampleQuotation().applyRateAdjustment("RECARGO_EDAD", new BigDecimal("0.10"));

        assertEquals(new BigDecimal("2200000.00"), updated.netPremium());
        assertEquals(new BigDecimal("2200000.00"), updated.totalPremium());
        assertEquals(List.of("TASA_BASE", "RECARGO_EDAD"), updated.appliedRules());
    }

    @Test
    void shouldApplyNegativeRateAdjustmentAsDiscount() {
        Quotation updated = sampleQuotation().applyRateAdjustment("DESCUENTO", new BigDecimal("-0.05"));

        assertEquals(new BigDecimal("1900000.00"), updated.netPremium());
        assertEquals(new BigDecimal("1900000.00"), updated.totalPremium());
        assertEquals(List.of("TASA_BASE", "DESCUENTO"), updated.appliedRules());
    }

    @Test
    void shouldApplyMultiplierToNetAndTotalPremium() {
        Quotation updated = sampleQuotation().applyMultiplier("PERDIDA_TOTAL", new BigDecimal("0.60"));

        assertEquals(new BigDecimal("1200000.00"), updated.netPremium());
        assertEquals(new BigDecimal("1200000.00"), updated.totalPremium());
        assertEquals(List.of("TASA_BASE", "PERDIDA_TOTAL"), updated.appliedRules());
    }

    @Test
    void shouldApplyVatOnlyToTalPremium() {
        Quotation updated = sampleQuotation().applyVat("IVA_19", new BigDecimal("0.19"));

        assertEquals(new BigDecimal("2000000.00"), updated.netPremium());
        assertEquals(new BigDecimal("2380000.00"), updated.totalPremium());
        assertEquals(List.of("TASA_BASE", "IVA_19"), updated.appliedRules());
    }
}