package com.ias.seguros.cotizador.reactivo.practice.day3;

import reactor.core.publisher.BufferOverflowStrategy;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

public class BatchQuotationProcessor {
    public static final String CORRELATION_ID_KEY = "correlationId";

    private final AtomicLong processedCount = new AtomicLong(0);
    private final AtomicLong droppedCount = new AtomicLong(0);

    public record BatchSummary(
            String correlationId,
            long processed,
            long dropped,
            BigDecimal totalPremium
    ) {
    }

    public Mono<BatchSummary> processBatch(Flux<InputData> incommingData) {
        return Mono.deferContextual(ctx -> {
            String correlationId = ctx.getOrDefault(CORRELATION_ID_KEY, "batch-sin-id");

            return incommingData
                    .limitRate(256)
                    .onBackpressureBuffer(
                            1_024,
                            dropped -> droppedCount.incrementAndGet(),
                            BufferOverflowStrategy.DROP_LATEST
                    )
                    .publishOn(Schedulers.parallel())
                    .map(inputData -> {

                    })
                    .checkpoint("BatchQuotationProcessor.processBatch", true)
                    .reduce(
                            new BatchSummary(correlationId, 0L, 0L, BigDecimal.ZERO),
                            (acc, offer) ->{

                            }
                    );
        });
    }
}
