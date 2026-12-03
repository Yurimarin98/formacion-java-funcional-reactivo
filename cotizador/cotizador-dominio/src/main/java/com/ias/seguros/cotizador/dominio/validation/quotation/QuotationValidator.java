package com.ias.seguros.cotizador.dominio.validation.quotation;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public final class QuotationValidator {

    private static final int MIN_DRIVER_AGE = 18;
    private static final int MIN_VEHICLE_MODEL_YEAR = 1990;
    private static final int MAX_VEHICLE_AGE_FOR_FULL_COVERAGE = 15;
    private static final BigDecimal MAX_COMMERCIAL_VALUE = new BigDecimal("500000000");

    private QuotationValidator() {
    }

    private static Function<Quotation, Optional<ValidationFailure>> minimumDriverAgeRule(LocalDate date) {
        return q -> q.customer().ageAt(date) < MIN_DRIVER_AGE
                ? Optional.of(new ValidationFailure(
                "CONDUCTOR_MENOR_EDAD",
                "El conductor debe tener al menos %d años".formatted(MIN_DRIVER_AGE)))
                : Optional.empty();
    }

    private static Function<Quotation, Optional<ValidationFailure>> minimumVehicleModelYearRule() {
        return q -> q.vehicle().modelYear() < MIN_VEHICLE_MODEL_YEAR
                ? Optional.of(new ValidationFailure(
                "MODELO_VEHICULO_NO_ASEGURABLE",
                "El modelo del vehículo no debe ser anterior a %d".formatted(MIN_VEHICLE_MODEL_YEAR)))
                : Optional.empty();
    }

    private static Function<Quotation, Optional<ValidationFailure>> fullCoverageMaxAgeRule(LocalDate date) {
        return q -> {
            int vehicleAge = q.vehicle().ageAt(date.getYear());
            boolean isTooOld = vehicleAge > MAX_VEHICLE_AGE_FOR_FULL_COVERAGE;
            return q.coverageType() == CoverageType.TODO_RIESGO && isTooOld
                    ? Optional.of(new ValidationFailure(
                    "VEHICULO_ANTIGUO_TODO_RIESGO",
                    "No se ofrece cobertura todo riesgo para vehículos con más de %d años".formatted(MAX_VEHICLE_AGE_FOR_FULL_COVERAGE)))
                    : Optional.empty();
        };
    }

    private static Function<Quotation, Optional<ValidationFailure>> maxCommercialValueRule() {
        return q -> q.vehicle().comercialValue().compareTo(MAX_COMMERCIAL_VALUE) > 0
                ? Optional.of(new ValidationFailure(
                "VALOR_COMERCIAL_EXCEDIDO",
                "El valor comercial supera el límite asegurable automático"))
                : Optional.empty();
    }

    private static Function<Quotation, Optional<ValidationFailure>> commercialUsageCoverageRule() {
        return q -> q.vehicle().usageType() == UsageType.COMERCIAL && q.coverageType() == CoverageType.TERCEROS_BASICO
                ? Optional.of(new ValidationFailure(
                "USO_COMERCIAL_COBERTURA_INSUFICIENTE",
                "Los vehículos de uso comercial requieren cobertura ampliada o todo riesgo"))
                : Optional.empty();
    }

    public static ValidationResult<Quotation> validate(Quotation quotation, LocalDate referenceDate) {
        DomainRequire.notNull(quotation, "La cotización es obligatoria");
        DomainRequire.notNull(referenceDate, "La fecha de referencia es obligatoria");

        List<Function<Quotation, Optional<ValidationFailure>>> rules = List.of(
                minimumDriverAgeRule(referenceDate),
                minimumVehicleModelYearRule(),
                fullCoverageMaxAgeRule(referenceDate),
                maxCommercialValueRule(),
                commercialUsageCoverageRule()
        );

        List<ValidationFailure> failures = rules.stream()
                .map(rule -> rule.apply(quotation))
                .flatMap(Optional::stream)
                .toList();

        return failures.isEmpty()
                ? ValidationResult.ok(quotation)
                : ValidationResult.errors(failures);
    }
}
