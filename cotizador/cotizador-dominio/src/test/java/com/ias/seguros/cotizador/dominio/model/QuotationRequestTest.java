package com.ias.seguros.cotizador.dominio.model;

import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class QuotationRequestTest {

    @Test
    void shouldCreateQuotationRequestWhenAllAttributesAreValid() {
        QuotationRequest request = new QuotationRequest(
                new Customer(
                        "  cc-987654321  ",
                        " Ana María López  ",
                        LocalDate.of(1998,8,22)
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
        );

        assertEquals("CC-987654321", request.customer().identification());
        assertEquals("Ana María López", request.customer().fullName());
        assertEquals(LocalDate.of(1998,8,22), request.customer().birthdayDate());
        assertEquals("ABC123", request.vehicle().licensePlate());
        assertEquals("Toyota", request.vehicle().brand());
        assertEquals(LineType.AUTOMOVILES, request.vehicle().line());
        assertEquals(2024, request.vehicle().modelYear());
        assertEquals(new BigDecimal("80000000"), request.vehicle().comercialValue());
        assertEquals(UsageType.PARTICULAR, request.vehicle().usageType());
        assertEquals(CoverageType.TERCEROS_BASICO, request.coverageType());
    }

    @Test
    void shouldHandleNullFieldsSafelyWithoutThrowingControlFlowException() {
        QuotationRequest request = new QuotationRequest(
                new Customer(
                        null,
                        null,
                        null
                ),
                new Vehicle(
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                ),
                null
        );

        assertEquals("", request.customer().identification());
        assertEquals("", request.customer().fullName());
        assertNull(request.customer().birthdayDate());
        assertEquals("", request.vehicle().licensePlate());
        assertEquals("", request.vehicle().brand());
        assertEquals(LineType.NO_ESPECIFICADO, request.vehicle().line());
        assertEquals(0, request.vehicle().modelYear());
        assertEquals(BigDecimal.ZERO, request.vehicle().comercialValue());
        assertEquals(UsageType.NO_ESPECIFICADO, request.vehicle().usageType());
        assertEquals(CoverageType.NO_ESPECIFICADO, request.coverageType());
    }
}