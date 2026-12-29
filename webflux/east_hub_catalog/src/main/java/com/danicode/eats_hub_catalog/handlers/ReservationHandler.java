package com.danicode.eats_hub_catalog.handlers;

import com.danicode.eats_hub_catalog.services.definitions.ReservationBusinessService;
import com.danicode.eats_hub_catalog.validators.ReactiveValidator;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.logging.Logger;

@Component
@RequiredArgsConstructor
public class ReservationHandler {

    private static final Logger logger = Logger.getLogger(ReservationHandler.class.getName());

    private final ReservationBusinessService reservationBusinessService;
    private final ReactiveValidator reactiveValidator;

    public Mono<ServerResponse> postReservation(ServerRequest serverRequest) {
        return null;
    }

    public Mono<ServerResponse> getReservationById(ServerRequest serverRequest) {
        return null;
    }

    public Mono<ServerResponse> updateReservation(ServerRequest serverRequest) {
        return null;
    }

    public Mono<ServerResponse> deleteReservation(ServerRequest serverRequest) {
        return null;
    }

    private Mono<UUID> parse(String uuid) {
        try {
            return Mono.just(UUID.fromString(uuid));
        } catch (IllegalArgumentException e) {
            return Mono.error(new ValidationException("Invalid UUID: " + e.getMessage()));
        }
    }
}
