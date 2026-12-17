package com.ias.seguros.cotizador.dominio.validation.quotationrequest;

import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;

public enum QuotationRequestErrorCode {
    SOLICITUD_COTIZACION_NULA("La cotización es obligatoria", true),
    DOCUMENTO_VACIO("El documento del cliente es obligatorio", false),
    NOMBRE_VACIO("El nombre del cliente es obligatorio", false),
    PLACA_VACIA("La placa del vehículo es obligatoria", false),
    PLACA_INVALIDA("La placa debe tener 3 letras y 3 números (ej. ABC123)", false),
    MARCA_VACIA("La marca del vehículo es obligatoria", false),
    USO_VEHICULO_VACIO("El tipo de uso del vehículo es obligatorio", true),
    COBERTURA_VACIA("El tipo de cobertura es obligatorio", true),
    FECHA_NACIMIENTO_VACIA("La fecha de nacimiento es obligatoria", true),
    FECHA_NACIMIENTO_FUTURA("La fecha de nacimiento no puede ser posterior a la fecha de evaluación", true),
    CONDUCTOR_MENOR_EDAD("El conductor debe tener al menos %d años", true),
    MODELO_VACIO("El año del modelo es obligatorio", true),
    MODELO_VEHICULO_NO_ASEGURABLE("El modelo del vehículo no puede ser anterior a %d", true),
    VEHICULO_ANTIGUO_TODO_RIESGO("No se ofrece cobertura todo riesgo para vehículos con más de %d años", true),
    VALOR_COMERCIAL_VACIO("El valor comercial es obligatorio", true),
    VALOR_COMERCIAL_NO_POSITIVO("El valor comercial debe ser mayor a %s", true),
    VALOR_COMERCIAL_EXCEDIDO("El valor comercial supera el límite asegurable automático de %s", true),
    USO_COMERCIAL_COBERTURA_INSUFICIENTE("Los vehículos de uso comercial requieren cobertura ampliada o todo riesgo", true);

    private final String messageTemplate;
    private final Boolean isBlock;

    QuotationRequestErrorCode(String messageTemplate, Boolean isBlock) {
        this.messageTemplate = messageTemplate;
        this.isBlock = isBlock;
    }

    public String code() {
        return name();
    }

    public String message(Object... args) {
        return args == null || args.length == 0
                ? messageTemplate
                : messageTemplate.formatted(args);
    }

    public Boolean isBlock() {
        return isBlock;
    }

    public ValidationFailure toFailure(Object... args) {
        return new ValidationFailure(name(), message(args));
    }
}
