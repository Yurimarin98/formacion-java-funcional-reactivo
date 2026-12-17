package com.ias.seguros.cotizador.dominio.formatter;

import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidatedQuotationFormatterTest {
    @Test
    void shouldFormatSingleFailureDirectly() {
        ValidationResult<ValidatedQuotation> singleError = ValidationResult.error(
                new ValidationFailure("CODIGO_PRUEBA", "Mensaje de rechazo único")
        );

        String formatted = ValidatedQuotationFormatter.format(singleError);

        assertEquals("Cotización rechazada: Mensaje de rechazo único", formatted);
    }

    @Test
    void shouldFormatMultipleFailuresDirectly() {
        ValidationResult<ValidatedQuotation> multiError = ValidationResult.errors(List.of(
                new ValidationFailure("ERR_1", "Primer error"),
                new ValidationFailure("ERR_2", "Segundo error")
        ));

        String formatted = ValidatedQuotationFormatter.format(multiError);

        assertEquals("Cotización rechazada por 2 motivos: ERR_1, ERR_2", formatted);
    }

    @Test
    void shouldThrowExceptionWhenArgumentsAreNull() {
        assertThrows(RuntimeException.class, () -> ValidatedQuotationFormatter.format(null));
    }
}