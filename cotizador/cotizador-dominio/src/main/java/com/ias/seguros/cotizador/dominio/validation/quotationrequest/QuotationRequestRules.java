package com.ias.seguros.cotizador.dominio.validation.quotationrequest;

import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;

import java.time.LocalDate;
import java.time.Period;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public final class QuotationRequestRules {

    private static final Pattern PLATE_PATTERN = Pattern.compile("^[A-Za-z]{3}\\d{3}$");

    private QuotationRequestRules() {
    }

    public static Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> buildRules(
            LocalDate evaluationDate,
            QuotationRequestPolicyLimits limits
    ) {
        QuotationRequestPolicyLimits effectiveLimits = limits != null ? limits : QuotationRequestPolicyLimits.DEFAULT;
        return defaultRules(evaluationDate, effectiveLimits);
    }

    private static Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> defaultRules(
            LocalDate evaluationDate,
            QuotationRequestPolicyLimits limits
    ) {
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        Predicate<QuotationRequest> hasIdentification = q -> q.customer() != null
                && q.customer().identification() != null
                && !q.customer().identification().isBlank();

        Predicate<QuotationRequest> hasFullName = q -> q.customer() != null
                && q.customer().fullName() != null
                && !q.customer().fullName().isBlank();

        Predicate<QuotationRequest> hasBirthDate = q -> q.customer() != null
                && q.customer().birthdayDate() != null;

        Predicate<QuotationRequest> hasValidBirthDate = hasBirthDate
                .and(q -> !q.customer().birthdayDate().isAfter(evaluationDate));

        Predicate<QuotationRequest> hasPlate = q -> q.vehicle() != null
                && q.vehicle().licensePlate() != null
                && !q.vehicle().licensePlate().isBlank();

        Predicate<QuotationRequest> hasBrand = q -> q.vehicle() != null
                && q.vehicle().brand() != null
                && !q.vehicle().brand().isBlank();

        Predicate<QuotationRequest> hasModelYear = q -> q.vehicle() != null
                && q.vehicle().modelYear() != null
                && q.vehicle().modelYear() > 0;

        Predicate<QuotationRequest> hasCommercialValue = q -> q.vehicle() != null
                && q.vehicle().comercialValue() != null;

        Predicate<QuotationRequest> hasUsageAndCoverage = q -> q.vehicle() != null
                && q.vehicle().usageType() != null
                && q.coverageType() != null;

        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rules = new EnumMap<>(QuotationRequestErrorCode.class);

        rules.put(QuotationRequestErrorCode.DOCUMENTO_VACIO, hasIdentification.negate());
        rules.put(QuotationRequestErrorCode.NOMBRE_VACIO, hasFullName.negate());

        rules.put(QuotationRequestErrorCode.PLACA_VACIA, hasPlate.negate());
        rules.put(QuotationRequestErrorCode.PLACA_INVALIDA, guarded(hasPlate, matches(
                q -> q.vehicle() != null && q.vehicle().licensePlate() != null ? q.vehicle().licensePlate() : null,
                PLATE_PATTERN
        )).negate());

        rules.put(QuotationRequestErrorCode.MARCA_VACIA, hasBrand.negate());

        rules.put(QuotationRequestErrorCode.USO_VEHICULO_VACIO,
                q -> q.vehicle() == null || q.vehicle().usageType() == null);

        rules.put(QuotationRequestErrorCode.COBERTURA_VACIA,
                q -> q.coverageType() == null);

        rules.put(QuotationRequestErrorCode.FECHA_NACIMIENTO_VACIA, hasBirthDate.negate());
        rules.put(QuotationRequestErrorCode.FECHA_NACIMIENTO_FUTURA, guarded(hasBirthDate,
                q -> !q.customer().birthdayDate().isAfter(evaluationDate)).negate());
        rules.put(QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD, guarded(hasValidBirthDate,
                q -> Period.between(q.customer().birthdayDate(), evaluationDate).getYears()
                        >= limits.minDriverAge()).negate());

        rules.put(QuotationRequestErrorCode.MODELO_VACIO, hasModelYear.negate());
        rules.put(QuotationRequestErrorCode.MODELO_VEHICULO_NO_ASEGURABLE, guarded(hasModelYear,
                q -> q.vehicle().modelYear() >= limits.minVehicleModelYear()).negate());
        rules.put(QuotationRequestErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO, guarded(
                hasModelYear.and(q -> q.coverageType() == CoverageType.TODO_RIESGO),
                q -> (evaluationDate.getYear() - q.vehicle().modelYear())
                        <= limits.maxVehicleAgeForFullCoverage()).negate());

        rules.put(QuotationRequestErrorCode.VALOR_COMERCIAL_VACIO, hasCommercialValue.negate());
        rules.put(QuotationRequestErrorCode.VALOR_COMERCIAL_NO_POSITIVO, guarded(hasCommercialValue,
                q -> q.vehicle().comercialValue().compareTo(limits.minCommercialValue()) > 0).negate());
        rules.put(QuotationRequestErrorCode.VALOR_COMERCIAL_EXCEDIDO, guarded(
                hasCommercialValue.and(q -> q.vehicle().comercialValue().compareTo(limits.minCommercialValue()) > 0),
                q -> q.vehicle().comercialValue().compareTo(limits.maxCommercialValue()) <= 0).negate());

        rules.put(QuotationRequestErrorCode.USO_COMERCIAL_COBERTURA_INSUFICIENTE, guarded(hasUsageAndCoverage,
                q -> !(q.vehicle().usageType() == UsageType.COMERCIAL && q.coverageType() == CoverageType.TERCEROS_BASICO)).negate());

        return Map.copyOf(rules);
    }

    public static Predicate<QuotationRequest> matches(Function<QuotationRequest, String> getter, Pattern pattern) {
        return q -> {
            String val = getter.apply(q);
            return val != null && pattern.matcher(val).matches();
        };
    }

    public static Predicate<QuotationRequest> guarded(Predicate<QuotationRequest> precondition, Predicate<QuotationRequest> rule) {
        return q -> !precondition.test(q) || rule.test(q);
    }
}

