package com.ias.seguros.cotizador.reactivo.subscriibers;

import org.reactivestreams.Subscription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.BaseSubscriber;
import reactor.core.publisher.SignalType;


public final class BatchLoggingSubscriber<T> extends BaseSubscriber<T> {
    private static final Logger log = LoggerFactory.getLogger(BatchLoggingSubscriber.class);

    private final int batchSize;
    private int pendingInBatch;

    public BatchLoggingSubscriber(int batchSize) {
        if (batchSize <= 0) {
            throw new IllegalArgumentException("El tamaño de lote debe ser mayor a 0");
        }
        this.batchSize = batchSize;
        this.pendingInBatch = 0;
    }

    public static <T> BatchLoggingSubscriber<T> ofFive() {
        return new BatchLoggingSubscriber<>(5);
    }

    @Override
    protected void hookOnSubscribe(Subscription subscription) {
        if (subscription == null) {
            throw new IllegalArgumentException("La subscripción es obligatoria");
        }

        log.info("[onSubscribe] Solicitando lote inicial de {} elementos", batchSize);
        request(batchSize);
    }

    @Override
    protected void hookOnNext(T value) {
        log.info("[onNext] Elemento recibido: {}", value);
        pendingInBatch--;

        if (pendingInBatch == 0) {
            log.info("[request] Lore completado, solicitando {} elementos más", batchSize);
            this.pendingInBatch = batchSize;
            request(batchSize);
        }
    }

    @Override
    protected void hookOnComplete() {
        log.info("[onComplete] Flujo completado sin más elementos");
    }

    @Override
    protected void hookOnError(Throwable throwable) {
        log.error("[onError] Error en el flujo: {}", throwable.getMessage());
    }

    @Override
    protected void hookOnCancel() {
        log.warn("[onCancel] Suscripción cancelada por el consumidor");
    }

    @Override
    protected void hookFinally(SignalType type) {
        log.info("[finally] Señal de cierre del flujo: {}", type);
    }
}
