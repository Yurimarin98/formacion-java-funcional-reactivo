package com.ias.seguros.cotizador.dominio.model.vehicle.valueobject;

public record ModelYear(int value) {
    private static final int MIN_MODEL_YEAR = 1990;

    public ModelYear {
        if (value < MIN_MODEL_YEAR) {
            throw new IllegalArgumentException("El modelo del vehículo no es válido");
        }
    }
}
