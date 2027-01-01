package com.danicode.eats_hub_catalog.services.impl;

import com.danicode.eats_hub_catalog.collections.ReservationCollection;
import com.danicode.eats_hub_catalog.enums.ReservationStatusEnum;
import com.danicode.eats_hub_catalog.exceptions.ResourceNotFoundException;
import com.danicode.eats_hub_catalog.repositories.ReservationRepository;
import com.danicode.eats_hub_catalog.repositories.RestaurantRepository;
import com.danicode.eats_hub_catalog.services.definitions.ReservationCrudService;
import com.danicode.eats_hub_catalog.validators.ReservationValidator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ReservationCrudServiceImpl implements ReservationCrudService {

    private static final Logger log = LoggerFactory.getLogger(ReservationCrudServiceImpl.class);
    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;
    private final ReservationValidator reservationValidator;

    @Override
    public Mono<ReservationCollection> createReservation(ReservationCollection reservation) {
        reservation.setId(UUID.randomUUID());
        final var validations = List.of(
                this.reservationValidator.validateRestauranteNotClosed(),
                this.reservationValidator.validateAvailability());
        return this.reservationValidator.applyValidations(reservation, validations)
                // si las validaciones son correctas, busca el restaurante
                .then(
                        this.restaurantRepository.findById(UUID.fromString(reservation.getRestaurantId()))
                                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Restaurant not found")))
                )
                .flatMap(restaurant -> {
                    if (Objects.isNull(reservation.getStatus())) {
                        reservation.setStatus(ReservationStatusEnum.PENDING);
                    }
                    log.info("Creating reservation with ID: {}", reservation.getId());
                    return this.reservationRepository.save(reservation);
                });
    }

    @Override
    public Mono<ReservationCollection> readByReservationId(UUID id) {
        return this.reservationRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Reservation not found")));
    }

    @Override
    public Flux<ReservationCollection> readByRestaurantId(UUID restaurantId, ReservationStatusEnum status) {
        return this.restaurantRepository.findById(restaurantId) // Mono
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Restaurant not found")))
                // Transformar Mono a Flux
                .flatMapMany(restaurant -> {
                    if (Objects.isNull(status)) {
                        log.info("Reading reservation with ID: {}", restaurant.getId());
                        return this.reservationRepository.findByRestaurantId(restaurantId.toString());
                    }

                    log.info("Reading reservation with ID {} and status {}", restaurant.getId(), status);
                    return this.reservationRepository.findByRestaurantIdAndStatus(restaurantId.toString(), status);
                });
    }

    @Override
    public Mono<ReservationCollection> updateReservation(UUID id, ReservationCollection reservation) {
        final var validations = List.of(
                this.reservationValidator.validateRestauranteNotClosed());
        // Existe la reservación
        return this.reservationRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Restaurant not found")))
                .flatMap(existingReservation -> {
                    log.info("Updating reservation with ID: {}", existingReservation.getId());
                    reservation.setRestaurantId(existingReservation.getRestaurantId());
                    return this.reservationValidator.applyValidations(reservation, validations)
                            .thenReturn(existingReservation);

                })
                .flatMap(existingReservation -> {
                    existingReservation.setStatus(reservation.getStatus());
                    existingReservation.setNotes(reservation.getNotes());
                    existingReservation.setDate(reservation.getDate());
                    existingReservation.setTime(reservation.getTime());
                    existingReservation.setCustomerName(reservation.getCustomerName());
                    existingReservation.setPartySize(reservation.getPartySize());

                    return this.reservationRepository.save(existingReservation);
                });
    }

    @Override
    public Mono<Void> deleteReservation(UUID id) {
        return this.reservationRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Restaurant not found")))
                .flatMap(this.reservationRepository::delete);
    }
}
