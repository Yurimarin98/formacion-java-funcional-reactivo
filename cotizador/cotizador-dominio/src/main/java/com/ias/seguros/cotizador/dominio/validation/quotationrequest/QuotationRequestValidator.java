package com.ias.seguros.cotizador.dominio.validation.quotationrequest;

import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.util.DomainRequire;
import com.ias.seguros.cotizador.dominio.validation.ValidationFailure;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class QuotationRequestValidator {
    private static final QuotationRequestPolicyLimits DEFAULT_LIMITS = QuotationRequestPolicyLimits.DEFAULT;

    private static final Map<QuotationRequestErrorCode, Function<QuotationRequestPolicyLimits, Object[]>> POLICY_ARGS_BY_CODE =
            createPolicyArgsByCode();

    private QuotationRequestValidator() {
    }

    public static ValidationResult<List<ValidationFailure>> validate(
            QuotationRequest quotationRequest,
            LocalDate evaluationDate
    ) {
        DomainRequire.notNull(evaluationDate, "La fecha de evaluación es obligatoria");

        QuotationRequestPolicyLimits effectiveLimits = DEFAULT_LIMITS;

        Map<QuotationRequestErrorCode, Predicate<QuotationRequest>> rulesByCode = QuotationRequestRules.buildRules(evaluationDate, effectiveLimits);

        if (quotationRequest == null) {
            return ValidationResult.error(QuotationRequestErrorCode.SOLICITUD_COTIZACION_NULA.toFailure());
        }

        Map<Boolean, List<ValidationFailure>> failuresByBlock = rulesByCode.entrySet().stream()
                .filter(entry -> entry.getValue() != null && entry.getValue().test(quotationRequest))
                .collect(Collectors.partitioningBy(
                        entry -> entry.getKey().isBlock(),
                        Collectors.mapping(
                                entry -> formatFailure(
                                        entry.getKey(),
                                        effectiveLimits
                                ),
                                Collectors.toList()
                        )
                ));

        List<ValidationFailure> blockingFailures =
                failuresByBlock.get(true);

        List<ValidationFailure> nonBlockingFailures =
                failuresByBlock.get(false);

        return blockingFailures.isEmpty() ?
                ValidationResult.ok(nonBlockingFailures)
                : ValidationResult.errors(blockingFailures);
    }

    private static ValidationFailure formatFailure(
            QuotationRequestErrorCode code,
            QuotationRequestPolicyLimits limits
    ) {
        Object[] args = POLICY_ARGS_BY_CODE
                .getOrDefault(code, ignored -> new Object[0])
                .apply(limits);
        return code.toFailure(args);
    }

    private static Map<QuotationRequestErrorCode, Function<QuotationRequestPolicyLimits, Object[]>> createPolicyArgsByCode() {
        Map<QuotationRequestErrorCode, Function<QuotationRequestPolicyLimits, Object[]>> argsMap =
                new EnumMap<>(QuotationRequestErrorCode.class);

        argsMap.put(QuotationRequestErrorCode.CONDUCTOR_MENOR_EDAD,
                limits -> new Object[]{limits.minDriverAge()});
        argsMap.put(QuotationRequestErrorCode.MODELO_VEHICULO_NO_ASEGURABLE,
                limits -> new Object[]{limits.minVehicleModelYear()});
        argsMap.put(QuotationRequestErrorCode.VEHICULO_ANTIGUO_TODO_RIESGO,
                limits -> new Object[]{limits.maxVehicleAgeForFullCoverage()});
        argsMap.put(QuotationRequestErrorCode.VALOR_COMERCIAL_NO_POSITIVO,
                limits -> new Object[]{limits.minCommercialValue()});
        argsMap.put(QuotationRequestErrorCode.VALOR_COMERCIAL_EXCEDIDO,
                limits -> new Object[]{limits.maxCommercialValue()});

        return Map.copyOf(argsMap);
    }
}