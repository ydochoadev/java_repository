package com.danicode.eats_hub_catalog.clients;

import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

@Component
public class PlannerMSClient {

    private static final Logger logger = Logger.getLogger(PlannerMSClient.class.getName());
    // Restaurante italiano no disponible
    private static final String UNAVAILABLE_RESTAURANT_ID = "dfcbe98d-392b-4b93-9a49-27005223d15d";

    public Mono<Boolean> verifyAvailability(String date, String time, UUID restaurantId) {
        // Regresa un valor
        return Mono.fromCallable(() -> !UNAVAILABLE_RESTAURANT_ID.equals(restaurantId.toString()))
                .delayElement(this.getRandomDuration())
                .doOnNext(reservation -> logger.info("Checking availability for restaurant: " + restaurantId.toString()));
    }

    private Duration getRandomDuration() {
        final var randomInt = ThreadLocalRandom.current().nextInt(20, 1000);
        return Duration.ofMillis(randomInt);
    }
}
