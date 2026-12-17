package com.ias.seguros.cotizador.dominio.benchmark;

import com.ias.seguros.cotizador.dominio.formatter.ValidatedQuotation;
import com.ias.seguros.cotizador.dominio.model.Customer;
import com.ias.seguros.cotizador.dominio.model.QuotationRequest;
import com.ias.seguros.cotizador.dominio.model.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.Vehicle;
import com.ias.seguros.cotizador.dominio.model.type.LineType;
import com.ias.seguros.cotizador.dominio.model.type.UsageType;
import com.ias.seguros.cotizador.dominio.report.QuotationBatchAnalytics;
import com.ias.seguros.cotizador.dominio.rule.SurchargeRuleEngine;
import com.ias.seguros.cotizador.dominio.validation.ValidationResult;
import org.openjdk.jmh.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 4, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(value = 2, warmups = 1)
public class QuotationStreamBenchmark {
    @Param({"100", "50000"})
    private int batchSize;

    private List<QuotationRequest> batch;
    private final LocalDate EVAL_DATE = LocalDate.of(2026, 12, 3);
    private final BigDecimal BASE_RATE = SurchargeRuleEngine.DEFAULT_BASE_RATE;

    @Setup
    public void setUp() {
        LineType[] lineTypes = LineType.values();
        UsageType[] usageTypes = UsageType.values();
        CoverageType[] coverageTypes = CoverageType.values();

        batch = IntStream.range(0, batchSize)
                .mapToObj(i -> {
                    Customer customer = new Customer(
                            "ID-" + i,
                            "Cliente " + 1,
                            LocalDate.of(1960 + (i % 50), (i % 12) + 1, (i % 28) + 1)
                    );

                    String licensePlate = String.format("ABC%03d", 100 + (i % 900));

                    Vehicle vehicle = new Vehicle(
                            "ABC123",
                            licensePlate,
                            lineTypes[i % lineTypes.length],
                            1988 + (i % 38),
                            new BigDecimal(30_000_000L + (i % 100) * 1_000_000L),
                            usageTypes[i % usageTypes.length]
                    );

                    return new QuotationRequest(
                            customer,
                            vehicle,
                            coverageTypes[i % coverageTypes.length]
                    );
                })
                .toList();
    }

    @Benchmark
    public List<ValidationResult<ValidatedQuotation>> sequentialStream() {
        return QuotationBatchAnalytics.processBatchSequential(batch, BASE_RATE, EVAL_DATE);
    }

    @Benchmark
    public List<ValidationResult<ValidatedQuotation>> parallelStream() {
        return QuotationBatchAnalytics.processBatchParallel(batch, BASE_RATE, EVAL_DATE);
    }
}
