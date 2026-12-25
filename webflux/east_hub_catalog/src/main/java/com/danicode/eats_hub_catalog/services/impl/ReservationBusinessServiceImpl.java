package com.danicode.eats_hub_catalog.services.impl;

import com.danicode.eats_hub_catalog.dtos.requests.ReservationRequest;
import com.danicode.eats_hub_catalog.dtos.responses.ReservationResponse;
import com.danicode.eats_hub_catalog.enums.ReservationStatusEnum;
import com.danicode.eats_hub_catalog.mappers.ReservationMapper;
import com.danicode.eats_hub_catalog.services.definitions.ReservationBusinessService;
import com.danicode.eats_hub_catalog.services.definitions.ReservationCrudService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class ReservationBusinessServiceImpl implements ReservationBusinessService {
    private static final Logger logger = Logger.getLogger(ReservationBusinessServiceImpl.class.getName());

    private final ReservationCrudService reservationCrudService;
    private final ReservationMapper reservationMapper;

    @Override
    public Mono<String> createReservation(ReservationRequest reservation) {
        logger.info("Creating reservation: " + reservation);

        // flatMap => combina 2 flujos
        return Mono.just(reservation)
                .transform(this.reservationMapper::toCollectionMono)
                .flatMap(this.reservationCrudService::createReservation)
                .map(savedReservation -> {
                    logger.info("Saved reservation: " + savedReservation);
                    return savedReservation.getId().toString();
                });
    }

    @Override
    public Mono<ReservationResponse> readByReservationId(UUID id) {
        logger.info("Reading reservation with ID: " + id);

        return this.reservationCrudService.readByReservationId(id)
                .transform(this.reservationMapper::toResponseMono)
                .doOnSuccess(response -> logger.info("Successfully read reservation with ID: " + id));
    }

    @Override
    public Flux<ReservationResponse> readByRestaurantId(UUID restaurantId, ReservationStatusEnum status) {
        logger.info("Reading reservation with restaurant ID: " + restaurantId);

        return this.reservationCrudService.readByRestaurantId(restaurantId, status)
                .transform(this.reservationMapper::toResponseFlux)
                .doOnComplete(() -> logger.info("Successfully read reservation with restaurant ID: " + restaurantId));
    }

    @Override
    public Mono<ReservationResponse> updateReservation(UUID id, ReservationRequest reservation) {
        logger.info("Updating reservation with ID: " + id);

        return Mono.just(reservation)
                .transform(this.reservationMapper::toCollectionMono)
                .flatMap(reservationCollection -> this.reservationCrudService.updateReservation(id, reservationCollection))
                .transform(this.reservationMapper::toResponseMono)
                .doOnNext(response -> logger.info("Successfully updated reservation with ID: " + id));
    }

    @Override
    public Mono<Void> deleteReservation(UUID id) {
        logger.info("Deleting reservation with ID: " + id);

        return this.reservationCrudService.deleteReservation(id)
                .doOnSuccess(response -> logger.info("Successfully deleted reservation with ID: " + id));
    }
}
