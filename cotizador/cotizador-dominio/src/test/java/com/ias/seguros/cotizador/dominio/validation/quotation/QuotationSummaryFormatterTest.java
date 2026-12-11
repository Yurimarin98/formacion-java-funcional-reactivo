package com.ias.seguros.cotizador.dominio.validation.quotation;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QuotationSummaryFormatterTest {
    @Test
    void shouldFormatSingleFailureDirectly() {
        var singleError = ValidationResult.<Quotation>error(
                new ValidationFailure("CODIGO_PRUEBA", "Mensaje de rechazo único")
        );

        String formatted = QuotationSummaryFormatter.format(singleError);

        assertEquals("Cotización rechazada: Mensaje de rechazo único", formatted);
    }

    @Test
    void shouldFormatMultipleFailuresDirectly() {
        var multiError = ValidationResult.<Quotation>errors(List.of(
                new ValidationFailure("ERR_1", "Primer error"),
                new ValidationFailure("ERR_2", "Segundo error")
        ));

        String formatted = QuotationSummaryFormatter.format(multiError);

        assertEquals("Cotización rechazada por 2 motivos: ERR_1, ERR_2", formatted);
    }

    @Test
    void shouldThrowExceptionWhenArgumentsAreNull() {
        assertThrows(RuntimeException.class, () -> QuotationSummaryFormatter.format(null));
    }
}