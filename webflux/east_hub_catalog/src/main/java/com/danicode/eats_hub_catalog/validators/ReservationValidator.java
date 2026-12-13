package com.danicode.eats_hub_catalog.validators;

import com.danicode.eats_hub_catalog.clients.PlannerMSClient;
import com.danicode.eats_hub_catalog.collections.ReservationCollection;
import com.danicode.eats_hub_catalog.collections.RestaurantCollection;
import com.danicode.eats_hub_catalog.exceptions.BusinessException;
import com.danicode.eats_hub_catalog.repositories.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ReservationValidator {

    private static final Logger log = LoggerFactory.getLogger(ReservationValidator.class);

    private final RestaurantRepository restaurantRepository;
    private final PlannerMSClient plannerMSClient;

    public <T> Mono<Void> applyValidations(T input, List<BusinessValidator<T>> validators) {
        if (validators == null || validators.isEmpty()) return Mono.empty();

        return validators.stream()
                // inicia con un mono vacío; El mono se ejecuta, esperando su validación; sigue con el siguiente
                .reduce(Mono.empty(), (chain, validator) -> chain.then(validator.validate(input)),
                        Mono::then
                );
    }

    public BusinessValidator<ReservationCollection> validateRestauranteNotClosed() {
        log.info("Validating Restaurante Not Closed");
        return reservation -> {
            final var restaurantId = UUID.fromString(reservation.getRestaurantId());
            return this.restaurantRepository.findById(restaurantId)
                    .switchIfEmpty(Mono.error(new BusinessException("Restaurant not found")))
                    .flatMap(restaurant -> {
                        if (this.isRestaurantClosed(restaurant, reservation.getTime())) {
                            return Mono.error(new BusinessException("Restaurant is closed"));
                        }
                        return Mono.empty();
                    });
        };
    }

    public BusinessValidator<ReservationCollection> validateAvailability() {
        log.info("Validating Availability");
        return reservation -> {
            final var restaurantId = UUID.fromString(reservation.getRestaurantId());

            return this.plannerMSClient.verifyAvailability(reservation.getDate(), reservation.getTime(), restaurantId)
                    .flatMap(isAvailable -> {
                        if (!isAvailable) return Mono.error(new BusinessException("Reservation is not available"));
                        return Mono.empty();
                    });
        };
    }

    public BusinessValidator<ReservationCollection> validateRestaurantIdBeforeUpdate() {
        log.info("Validating Restaurant Id Before Update");
        return reservation -> {
            final var restaurantId = UUID.fromString(reservation.getRestaurantId());
            return this.restaurantRepository.findById(restaurantId)
                    .switchIfEmpty(Mono.error(new BusinessException("Restaurant not found")))
                    .flatMap(restaurant -> {
                        if (!restaurant.getId().equals(UUID.fromString(reservation.getRestaurantId()))) {
                            return Mono.error(new BusinessException("Restaurant Id must be the same as the original restaurant"));
                        }
                        return Mono.empty();
                    });

        };
    }

    private boolean isRestaurantClosed(RestaurantCollection restaurant, String reservationTime) {
        try {
            if (Objects.isNull(restaurant.getCapacity()) || Objects.isNull(reservationTime)) {
                return true;
            }

            LocalDateTime closeTime = LocalDateTime.parse(restaurant.getCloseAt(), DateTimeFormatter.ofPattern("HH:mm"));
            LocalDateTime reservationLocalTime = LocalDateTime.parse(reservationTime, DateTimeFormatter.ofPattern("HH:mm"));

            return reservationLocalTime.isAfter(closeTime);
        } catch (Exception e) {
            log.error("Error on verify closed time {}", e.getMessage());
            return true;
        }
    }
}
