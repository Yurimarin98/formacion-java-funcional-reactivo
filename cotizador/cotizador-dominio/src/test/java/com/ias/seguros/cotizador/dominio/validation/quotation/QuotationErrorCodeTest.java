package com.ias.seguros.cotizador.dominio.validation.quotation;

import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class QuotationErrorCodeTest {

    @ParameterizedTest
    @EnumSource(QuotationErrorCode.class)
    void shouldExposeCodeMatchingEnumNameAndNonBlankTemplate(QuotationErrorCode errorCode) {
        assertEquals(errorCode.name(), errorCode.code());
        assertNotNull(errorCode.message());
        assertFalse(errorCode.message().isBlank());
    }

    @ParameterizedTest
    @CsvSource({
            "COTIZACION_NULA, La cotización es obligatoria",
            "DOCUMENTO_VACIO, El documento del cliente es obligatorio",
            "NOMBRE_VACIO, El nombre del cliente es obligatorio",
            "PLACA_VACIA, La placa del vehículo es obligatoria",
            "PLACA_INVALIDA, La placa debe tener 3 letras y 3 números (ej. ABC123)",
            "MARCA_VACIA, La marca del vehículo es obligatoria",
            "USO_VEHICULO_VACIO, El tipo de uso del vehículo es obligatorio",
            "COBERTURA_VACIA, El tipo de cobertura es obligatorio",
            "FECHA_NACIMIENTO_VACIA, La fecha de nacimiento es obligatoria",
            "FECHA_NACIMIENTO_FUTURA, La fecha de nacimiento no puede ser posterior a la fecha de evaluación",
            "MODELO_VACIO, El año del modelo es obligatorio",
            "VALOR_COMERCIAL_VACIO, El valor comercial es obligatorio",
            "USO_COMERCIAL_COBERTURA_INSUFICIENTE, Los vehículos de uso comercial requieren cobertura ampliada o todo riesgo"
    })
    void shouldReturnExpectedMessageForStaticCodes(QuotationErrorCode code, String expectedMessage) {
        ValidationFailure failure = code.toFailure();

        assertEquals(expectedMessage, code.message());
        assertEquals(code.name(), failure.code());
        assertEquals(expectedMessage, failure.message());
    }

    @Test
    void shouldFormatDriverMinimumAgeMessageAndFailure() {
        int minAge = 18;
        String expectedMessage = "El conductor debe tener al menos 18 años";

        String formatted = QuotationErrorCode.CONDUCTOR_MENOR_EDAD.message(minAge);
        ValidationFailure failure = QuotationErrorCode.CONDUCTOR_MENOR_EDAD.toFailure(minAge);

        assertEquals(expectedMessage, formatted);
        assertEquals(expectedMessage, failure.message());
    }

    @Test
    void shouldFormatVehicleModelYearAndFullCoverageAgeMessages() {
        int minVehicleModelYear = 1990;
        int maxVehicleAgeForFullCoverage = 15;

        ValidationFailure modelFailure = QuotationErrorCode.MODELO_VEHICULO_NO_ASEGURABLE.toFailure(minVehicleModelYear);
        ValidationFailure oldFullCoverageFailure = QuotationErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO.toFailure(maxVehicleAgeForFullCoverage);

        assertEquals("El modelo del vehículo no puede ser anterior a 1990", modelFailure.message());
        assertEquals(
                "No se ofrece cobertura todo riesgo para vehículos con más de 15 años",
                oldFullCoverageFailure.message()
        );
    }

    @Test
    void shouldFormatCommercialValueMessagesWithPolicyLimits() {
        BigDecimal minValue = BigDecimal.ZERO;
        BigDecimal maxValue = new BigDecimal("500000000");

        ValidationFailure nonPositiveFailure =
                QuotationErrorCode.VALOR_COMERCIAL_NO_POSITIVO.toFailure(minValue);
        ValidationFailure exceededFailure =
                QuotationErrorCode.VALOR_COMERCIAL_EXCEDIDO.toFailure(maxValue);

        assertEquals("El valor comercial debe ser mayor a 0", nonPositiveFailure.message());
        assertEquals("El valor comercial supera el límite asegurable automático de 500000000",
                exceededFailure.message()
        );
    }

    @Test
    void shouldReturnRawTemplateWhenArgsAreNullOrEmpty() {
        String template = QuotationErrorCode.CONDUCTOR_MENOR_EDAD.message();

        assertEquals("El conductor debe tener al menos %d años", template);
        assertEquals(template, QuotationErrorCode.CONDUCTOR_MENOR_EDAD.message((Object[]) null));
    }
}
