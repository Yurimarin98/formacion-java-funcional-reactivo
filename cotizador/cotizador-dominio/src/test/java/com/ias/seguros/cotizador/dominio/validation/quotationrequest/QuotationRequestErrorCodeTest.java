package com.ias.seguros.cotizador.dominio.validation.quotationrequest;

import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class QuotationRequestErrorCodeTest {

    @ParameterizedTest
    @EnumSource(QuotationRequestErrorCode.class)
    void shouldExposeCodeMatchingEnumNameAndNonBlankTemplate(QuotationRequestErrorCode errorCode) {
        assertEquals(errorCode.name(), errorCode.code());
        assertNotNull(errorCode.message());
        assertFalse(errorCode.message().isBlank());
    }

    @ParameterizedTest
    @CsvSource({
            "SOLICITUD_COTIZACION_NULA, La cotización es obligatoria, true",
            "DOCUMENTO_VACIO, El documento del cliente es obligatorio, false",
            "NOMBRE_VACIO, El nombre del cliente es obligatorio, false",
            "PLACA_VACIA, La placa del vehículo es obligatoria, false",
            "PLACA_INVALIDA, La placa debe tener 3 letras y 3 números (ej. ABC123), false",
            "MARCA_VACIA, La marca del vehículo es obligatoria, false",
            "USO_VEHICULO_VACIO, El tipo de uso del vehículo es obligatorio, true",
            "COBERTURA_VACIA, El tipo de cobertura es obligatorio, true",
            "FECHA_NACIMIENTO_VACIA, La fecha de nacimiento es obligatoria, true",
            "FECHA_NACIMIENTO_FUTURA, La fecha de nacimiento no puede ser posterior a la fecha de evaluación, true",
            "MODELO_VACIO, El año del modelo es obligatorio, true",
            "VALOR_COMERCIAL_VACIO, El valor comercial es obligatorio, true",
            "USO_COMERCIAL_COBERTURA_INSUFICIENTE, Los vehículos de uso comercial requieren cobertura ampliada o todo riesgo, true"
    })
    void shouldReturnExpectedMessageForStaticCodes(QuotationRequestErrorCode code, String expectedMessage) {
        ValidationFailure failure = code.toFailure();

        assertEquals(expectedMessage, code.message());
        assertEquals(code.name(), failure.code());
        assertEquals(expectedMessage, failure.message());
    }

    @Test
    void shouldFormatDriverMinimumAgeMessageAndFailure() {
        int minAge = 18;
        String expectedMessage = "El conductor debe tener al menos 18 años";

        String formatted = QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD.message(minAge);
        ValidationFailure failure = QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD.toFailure(minAge);

        assertEquals(expectedMessage, formatted);
        assertEquals(expectedMessage, failure.message());
    }

    @Test
    void shouldFormatVehicleModelYearAndFullCoverageAgeMessages() {
        int minVehicleModelYear = 1990;
        int maxVehicleAgeForFullCoverage = 15;

        ValidationFailure modelFailure = QuotationRequestErrorCode.MODELO_VEHICULO_NO_ASEGURABLE.toFailure(minVehicleModelYear);
        ValidationFailure oldFullCoverageFailure = QuotationRequestErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO.toFailure(maxVehicleAgeForFullCoverage);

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
                QuotationRequestErrorCode.VALOR_COMERCIAL_NO_POSITIVO.toFailure(minValue);
        ValidationFailure exceededFailure =
                QuotationRequestErrorCode.VALOR_COMERCIAL_EXCEDIDO.toFailure(maxValue);

        assertEquals("El valor comercial debe ser mayor a 0", nonPositiveFailure.message());
        assertEquals("El valor comercial supera el límite asegurable automático de 500000000",
                exceededFailure.message()
        );
    }

    @Test
    void shouldReturnRawTemplateWhenArgsAreNullOrEmpty() {
        String template = QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD.message();

        assertEquals("El conductor debe tener al menos %d años", template);
        assertEquals(template, QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD.message((Object[]) null));
    }
}
