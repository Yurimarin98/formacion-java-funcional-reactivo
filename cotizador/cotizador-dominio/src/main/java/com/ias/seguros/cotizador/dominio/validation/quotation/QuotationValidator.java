package com.ias.seguros.cotizador.dominio.validation.quotation;

import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

public final class QuotationValidator {
    private static final QuotationPolicyLimits DEFAULT_LIMITS = QuotationPolicyLimits.DEFAULT;

    private static final Map<QuotationErrorCode, Function<QuotationPolicyLimits, Object[]>> POLICY_ARGS_BY_CODE =
            createPolicyArgsByCode();

    private QuotationValidator() {
    }

    public static ValidationResult<Quotation> validate(
            Quotation quotation,
            LocalDate evaluationDate
    ) {
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        QuotationPolicyLimits effectiveLimits = DEFAULT_LIMITS;

        Map<QuotationErrorCode, Predicate<Quotation>> rulesByCode = QuotationRules.buildRules(evaluationDate, effectiveLimits);

        if (quotation == null) {
            return ValidationResult.error(QuotationErrorCode.COTIZACION_NULA.toFailure());
        }

        List<ValidationFailure> failures = rulesByCode.entrySet().stream()
                .filter(entry -> entry.getValue() != null && !entry.getValue().test(quotation))
                .map(entry -> formatFailure(entry.getKey(), effectiveLimits))
                .toList();

        return failures.isEmpty()
                ? ValidationResult.ok(quotation)
                : ValidationResult.errors(failures);
    }

    private static ValidationFailure formatFailure(
            QuotationErrorCode code,
            QuotationPolicyLimits limits
    ) {
        Object[] args = POLICY_ARGS_BY_CODE
                .getOrDefault(code, ignored -> new Object[0])
                .apply(limits);
        return code.toFailure(args);
    }

    private static Map<QuotationErrorCode, Function<QuotationPolicyLimits, Object[]>> createPolicyArgsByCode() {
        Map<QuotationErrorCode, Function<QuotationPolicyLimits, Object[]>> argsMap =
                new EnumMap<>(QuotationErrorCode.class);

        argsMap.put(QuotationErrorCode.CONDUCTOR_MENOR_EDAD,
                limits -> new Object[]{limits.minDriverAge()});
        argsMap.put(QuotationErrorCode.MODELO_VEHICULO_NO_ASEGURABLE,
                limits -> new Object[]{limits.minVehicleModelYear()});
        argsMap.put(QuotationErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO,
                limits -> new Object[]{limits.maxVehicleAgeForFullCoverage()});
        argsMap.put(QuotationErrorCode.VALOR_COMERCIAL_NO_POSITIVO,
                limits -> new Object[]{limits.minCommercialValue()});
        argsMap.put(QuotationErrorCode.VALOR_COMERCIAL_EXCEDIDO,
                limits -> new Object[]{limits.maxCommercialValue()});

        return Map.copyOf(argsMap);
    }
}