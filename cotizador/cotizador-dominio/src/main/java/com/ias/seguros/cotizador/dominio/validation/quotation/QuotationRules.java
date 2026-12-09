package com.ias.seguros.cotizador.dominio.validation.quotation;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.time.LocalDate;
import java.time.Period;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class QuotationRules {

    private static final Pattern PLATE_PATTERN = Pattern.compile("^[A-Za-z]{3}\\d{3}$");

    private QuotationRules() {
    }

    public static Map<QuotationErrorCode, Predicate<Quotation>> buildRules(
            LocalDate evaluationDate,
            QuotationPolicyLimits limits
    ) {
        QuotationPolicyLimits effectiveLimits = limits != null ? limits : QuotationPolicyLimits.DEFAULT;
        return defaultRules(evaluationDate, effectiveLimits);
    }

    private static Map<QuotationErrorCode, Predicate<Quotation>> defaultRules(
            LocalDate evaluationDate,
            QuotationPolicyLimits limits
    ) {
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        Predicate<Quotation> hasIdentification = q -> q.customer() != null
                && q.customer().identification() != null
                && !q.customer().identification().isBlank();

        Predicate<Quotation> hasFullName = q -> q.customer() != null
                && q.customer().fullName() != null
                && !q.customer().fullName().isBlank();

        Predicate<Quotation> hasBirthDate = q -> q.customer() != null
                && q.customer().birthdayDate() != null;

        Predicate<Quotation> hasValidBirthDate = hasBirthDate
                .and(q -> !q.customer().birthdayDate().isAfter(evaluationDate));

        Predicate<Quotation> hasPlate = q -> q.vehicle() != null
                && q.vehicle().licensePlate() != null
                && !q.vehicle().licensePlate().isBlank();

        Predicate<Quotation> hasBrand = q -> q.vehicle() != null
                && q.vehicle().brand() != null
                && !q.vehicle().brand().isBlank();

        Predicate<Quotation> hasModelYear = q -> q.vehicle() != null
                && q.vehicle().modelYear() != null;

        Predicate<Quotation> hasCommercialValue = q -> q.vehicle() != null
                && q.vehicle().comercialValue() != null;

        Predicate<Quotation> hasUsageAndCoverage = q -> q.vehicle() != null
                && q.vehicle().usageType() != null
                && q.coverageType() != null;

        Map<QuotationErrorCode, Predicate<Quotation>> rules = new EnumMap<>(QuotationErrorCode.class);

        rules.put(QuotationErrorCode.DOCUMENTO_VACIO, hasIdentification);
        rules.put(QuotationErrorCode.NOMBRE_VACIO, hasFullName);

        rules.put(QuotationErrorCode.PLACA_VACIA, hasPlate);
        rules.put(QuotationErrorCode.PLACA_INVALIDA, guarded(hasPlate, matches(
                q -> q.vehicle() != null && q.vehicle().licensePlate() != null ? q.vehicle().licensePlate() : null,
                PLATE_PATTERN
        )));

        rules.put(QuotationErrorCode.MARCA_VACIA, hasBrand);

        rules.put(QuotationErrorCode.USO_VEHICULO_VACIO,
                q -> q.vehicle() != null && q.vehicle().usageType() != null);

        rules.put(QuotationErrorCode.COBERTURA_VACIA,
                q -> q.coverageType() != null);

        rules.put(QuotationErrorCode.FECHA_NACIMIENTO_VACIA, hasBirthDate);
        rules.put(QuotationErrorCode.FECHA_NACIMIENTO_FUTURA, guarded(hasBirthDate,
                q -> !q.customer().birthdayDate().isAfter(evaluationDate)));
        rules.put(QuotationErrorCode.CONDUCTOR_MENOR_EDAD, guarded(hasValidBirthDate,
                q -> Period.between(q.customer().birthdayDate(), evaluationDate).getYears()
                        >= limits.minDriverAge()));

        rules.put(QuotationErrorCode.MODELO_VACIO, hasModelYear);
        rules.put(QuotationErrorCode.MODELO_VEHICULO_NO_ASEGURABLE, guarded(hasModelYear,
                q -> q.vehicle().modelYear() >= limits.minVehicleModelYear()));
        rules.put(QuotationErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO, guarded(
                hasModelYear.and(q -> q.coverageType() == CoverageType.TODO_RIESGO),
                q -> (evaluationDate.getYear() - q.vehicle().modelYear())
                        <= limits.maxVehicleAgeForFullCoverage()));

        rules.put(QuotationErrorCode.VALOR_COMERCIAL_VACIO, hasCommercialValue);
        rules.put(QuotationErrorCode.VALOR_COMERCIAL_NO_POSITIVO, guarded(hasCommercialValue,
                q -> q.vehicle().comercialValue().compareTo(limits.minCommercialValue()) > 0));
        rules.put(QuotationErrorCode.VALOR_COMERCIAL_EXCEDIDO, guarded(
                hasCommercialValue.and(q -> q.vehicle().comercialValue().compareTo(limits.minCommercialValue()) > 0),
                q -> q.vehicle().comercialValue().compareTo(limits.maxCommercialValue()) <= 0));

        rules.put(QuotationErrorCode.USO_COMERCIAL_COBERTURA_INSUFICIENTE, guarded(hasUsageAndCoverage,
                q -> !(q.vehicle().usageType() == UsageType.COMERCIAL && q.coverageType() == CoverageType.TERCEROS_BASICO)));

        return Map.copyOf(rules);
    }

    public static Predicate<Quotation> matches(Function<Quotation, String> getter, Pattern pattern) {
        return q -> {
            String val = getter.apply(q);
            return val != null && pattern.matcher(val).matches();
        };
    }

    public static Predicate<Quotation> guarded(Predicate<Quotation> precondition, Predicate<Quotation> rule) {
        return q -> !precondition.test(q) || rule.test(q);
    }
}

