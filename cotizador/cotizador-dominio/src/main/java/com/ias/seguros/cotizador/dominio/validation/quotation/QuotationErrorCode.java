package com.ias.seguros.cotizador.dominio.validation.quotation;

import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;

public enum QuotationErrorCode {
    COTIZACION_NULA("La cotización es obligatoria"),
    DOCUMENTO_VACIO("El documento del cliente es obligatorio"),
    NOMBRE_VACIO("El nombre del cliente es obligatorio"),
    PLACA_VACIA("La placa del vehículo es obligatoria"),
    PLACA_INVALIDA("La placa debe tener 3 letras y 3 números (ej. ABC123)"),
    MARCA_VACIA("La marca del vehículo es obligatoria"),
    USO_VEHICULO_VACIO("El tipo de uso del vehículo es obligatorio"),
    COBERTURA_VACIA("El tipo de cobertura es obligatorio"),
    FECHA_NACIMIENTO_VACIA("La fecha de nacimiento es obligatoria"),
    FECHA_NACIMIENTO_FUTURA("La fecha de nacimiento no puede ser posterior a la fecha de evaluación"),
    CONDUCTOR_MENOR_EDAD("El conductor debe tener al menos %d años"),
    MODELO_VACIO("El año del modelo es obligatorio"),
    MODELO_VEHICULO_NO_ASEGURABLE("El modelo del vehículo no puede ser anterior a %d"),
    VEHICULO_ANTIGUO_TODO_RIESGO("No se ofrece cobertura todo riesgo para vehículos con más de %d años"),
    VALOR_COMERCIAL_VACIO("El valor comercial es obligatorio"),
    VALOR_COMERCIAL_NO_POSITIVO("El valor comercial debe ser mayor a %s"),
    VALOR_COMERCIAL_EXCEDIDO("El valor comercial supera el límite asegurable automático de %s"),
    USO_COMERCIAL_COBERTURA_INSUFICIENTE("Los vehículos de uso comercial requieren cobertura ampliada o todo riesgo");

    private final String messageTemplate;

    QuotationErrorCode(String messageTemplate) {
        this.messageTemplate = messageTemplate;
    }

    public String code() {
        return name();
    }

    public String message(Object... args) {
        return args == null || args.length == 0
                ? messageTemplate
                : messageTemplate.formatted(args);
    }

    public ValidationFailure toFailure(Object... args) {
        return new ValidationFailure(name(), message(args));
    }
}
