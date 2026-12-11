package com.ias.seguros.cotizador.dominio.benchmark;

import com.ias.seguros.cotizador.dominio.model.customer.Customer;
import com.ias.seguros.cotizador.dominio.model.quotation.Quotation;
import com.ias.seguros.cotizador.dominio.model.quotation.type.CoverageType;
import com.ias.seguros.cotizador.dominio.model.vehicle.Vehicle;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.Line;
import com.ias.seguros.cotizador.dominio.model.vehicle.type.UsageType;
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

    private List<Quotation> batch;
    private LocalDate referenceDate;

    @Setup
    public void setUp() {
        referenceDate = LocalDate.of(2026, 12, 3);
        Line[] lines = Line.values();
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
                            lines[i % lines.length],
                            1988 + (i % 38),
                            new BigDecimal(30_000_000L + (i % 100) * 1_000_000L),
                            usageTypes[i % usageTypes.length]
                    );

                    return Quotation.initial(
                            customer,
                            vehicle,
                            coverageTypes[i % coverageTypes.length],
                            SurchargeRuleEngine.DEFAULT_BASE_RATE,
                            referenceDate
                    );
                })
                .toList();
    }

    @Benchmark
    public List<ValidationResult<Quotation>> sequentialStream() {
        return QuotationBatchAnalytics.processBatchSequential(batch, referenceDate);
    }

    @Benchmark
    public List<ValidationResult<Quotation>> parallelStream() {
        return QuotationBatchAnalytics.processBatchParallel(batch, referenceDate);
    }
}
