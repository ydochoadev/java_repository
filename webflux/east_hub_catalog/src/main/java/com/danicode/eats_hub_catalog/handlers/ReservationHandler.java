package com.danicode.eats_hub_catalog.handlers;

import com.danicode.eats_hub_catalog.dtos.requests.ReservationRequest;
import com.danicode.eats_hub_catalog.services.definitions.ReservationBusinessService;
import com.danicode.eats_hub_catalog.validators.ReactiveValidator;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

@Component
@RequiredArgsConstructor
public class ReservationHandler {

    private static final Logger logger = Logger.getLogger(ReservationHandler.class.getName());

    private final ReservationBusinessService reservationBusinessService;
    private final ReactiveValidator reactiveValidator;

    public Mono<ServerResponse> postReservation(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(ReservationRequest.class)
                .flatMap(this.reactiveValidator::validate)
                .flatMap(this.reservationBusinessService::createReservation)
                .flatMap(id ->
                        ServerResponse
                                .created(URI.create("/reservation/" + id))
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(Map.of("Resource", "/reservation/" + id)))
                .doOnSuccess(response -> logger.info("Reservation created: " + response))
                .doOnError(error -> logger.warning("Error while creating reservation with error: " + error.getMessage()));

    }

    public Mono<ServerResponse> getReservationById(ServerRequest serverRequest) {
        final String id = serverRequest.pathVariable("id");
        return this.parseUUID(id)
                .flatMap(this.reservationBusinessService::readByReservationId)
                .flatMap(reservationResponse -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(reservationResponse))
                .switchIfEmpty(ServerResponse.notFound().build())
                .doOnSuccess(reservation -> logger.info("Reservation found: " + reservation))
                .doOnError(error -> logger.warning("Error while reading reservation with error: " + error.getMessage()));

    }

    public Mono<ServerResponse> updateReservation(ServerRequest serverRequest) {
        final String id = serverRequest.pathVariable("id");
        return this.parseUUID(id)
                .flatMap(uuid -> serverRequest.bodyToMono(ReservationRequest.class)
                        .flatMap(this.reactiveValidator::validate)
                        .flatMap(reservationReq -> this.reservationBusinessService.updateReservation(uuid, reservationReq)))
                .flatMap(updateReservation -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(updateReservation))
                .switchIfEmpty(ServerResponse.notFound().build())
                .doOnSuccess(reservation -> logger.info("Reservation updated: " + reservation))
                .doOnError(error -> logger.warning("Error while updating reservation with error: " + error.getMessage()));
    }

    public Mono<ServerResponse> deleteReservation(ServerRequest serverRequest) {
        final String id = serverRequest.pathVariable("id");
        return this.parseUUID(id)
                .flatMap(this.reservationBusinessService::deleteReservation)
                // como no devuelve nada (void), se coloca then
                .then(ServerResponse.noContent().build())
                .doOnSuccess(serverResponse -> logger.info("Reservation deleted: " + serverResponse))
                .doOnError(throwable -> logger.warning("Could not delete reservation: " + throwable.getMessage()));
    }

    private Mono<UUID> parseUUID(String uuid) {
        try {
            return Mono.just(UUID.fromString(uuid));
        } catch (IllegalArgumentException e) {
            return Mono.error(new ValidationException("Invalid UUID: " + e.getMessage()));
        }
    }
}
