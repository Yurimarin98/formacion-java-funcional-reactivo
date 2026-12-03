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
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class QuotationStreamBenchmark {
    @Param({"100", "50000"})
    private int batchSize;

    private List<Quotation> batch;
    private LocalDate referenceDate;

    @Setup
    public void setUp() {
        referenceDate = LocalDate.of(2026, 12, 3);
        Customer customer = new Customer(
                "123456",
                "Ana Gomez",
                LocalDate.of(1992, 4, 15)
        );
        Vehicle vehicle = new Vehicle(
                "ABC123",
                "Toyota",
                Line.AUTOMOVILES,
                2020,
                new BigDecimal("75000000"),
                UsageType.PARTICULAR
        );
        Quotation template = Quotation.initial(
                customer,
                vehicle,
                CoverageType.TODO_RIESGO,
                SurchargeRuleEngine.DEFAULT_BASE_RATE,
                referenceDate
        );

        batch = IntStream.range(0, batchSize)
                .mapToObj(i -> template)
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
