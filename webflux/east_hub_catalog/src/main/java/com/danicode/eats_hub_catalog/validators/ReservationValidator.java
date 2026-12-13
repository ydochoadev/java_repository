package com.danicode.eats_hub_catalog.validators;

import com.danicode.eats_hub_catalog.collections.ReservationCollection;
import com.danicode.eats_hub_catalog.repositories.ReservationRepository;
import com.danicode.eats_hub_catalog.repositories.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ReservationValidator {

    private static final Logger log = LoggerFactory.getLogger(ReservationValidator.class);

    private final ReservationRepository reservationRepository;
    private final RestaurantRepository restaurantRepository;

    public <T> Mono<Void> applyValidations(T input, List<BusinessValidator<T>> validators) {
        return null;
    }

    public BusinessValidator<ReservationCollection> validateRestauranteNotClose(ReservationCollection reservation) {
        return null;
    }

    public BusinessValidator<ReservationCollection> validateAvailability(ReservationCollection reservation) {
        return null;
    }

    public BusinessValidator<ReservationCollection> validateRestaurantIdBeforeUpdate(ReservationCollection reservation) {
        return null;
    }
}
