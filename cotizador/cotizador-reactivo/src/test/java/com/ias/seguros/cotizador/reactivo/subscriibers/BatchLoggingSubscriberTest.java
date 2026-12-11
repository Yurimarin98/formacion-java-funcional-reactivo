package com.ias.seguros.cotizador.reactivo.subscriibers;

import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BatchLoggingSubscriberTest {
    @Test
    void shouldConsumeTwelveItemsInBatchesOfFiveUsingSubscriber() {
        List<String> items = List.of(
                "COT-01", "COT-02", "COT-03", "COT-04", "COT-05",
                "COT-06", "COT-07", "COT-08", "COT-09", "COT-10",
                "COT-11", "COT-12"
        );

        Flux<String> flux = Flux.fromIterable(items);

        BatchLoggingSubscriber<String> subscriber = BatchLoggingSubscriber.ofFive();

        assertDoesNotThrow(() -> flux.subscribe(subscriber));

        StepVerifier.create(flux)
                .expectSubscription()
                .thenRequest(5)
                .expectNext("COT-01", "COT-02", "COT-03", "COT-04", "COT-05")
                .thenRequest(5)
                .expectNext("COT-06", "COT-07", "COT-08", "COT-09", "COT-10")
                .thenRequest(5)
                .expectNext("COT-11", "COT-12")
                .verifyComplete();
    }

    @Test
    void shouldPropagateErrorSignalCleanly() {
        Flux<String> failingFlux = Flux.just("COT-01", "COT-02")
                .concatWith(Flux.error(new IllegalStateException("Fallo en lote")));

        BatchLoggingSubscriber<String> subscriber = BatchLoggingSubscriber.ofFive();
        assertDoesNotThrow(() -> failingFlux.subscribe(subscriber));

        StepVerifier.create(failingFlux, 5)
                .expectNext("COT-01", "COT-02")
                .expectErrorMatches(ex -> ex instanceof IllegalStateException
                        && "Fallo en lote".equals(ex.getMessage()))
                .verify();
    }

    @Test
    void shouldCancelSubscriptionAfterFirstBatchOfFive() {
        Flux<Integer> infiniteOrLargeFlux = Flux.range(1, 20);

        StepVerifier.create(infiniteOrLargeFlux, 5)
                .expectNext(1, 2, 3, 4, 5)
                .thenCancel()
                .verify();
    }
}