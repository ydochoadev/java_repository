package com.danicode.eats_hub_catalog.services.definitions;

import com.danicode.eats_hub_catalog.dtos.responses.RestaurantResponse;
import com.danicode.eats_hub_catalog.enums.PriceEnum;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface RestaurantBusinessService {
    Flux<RestaurantResponse> readAllRestaurants();

    Flux<RestaurantResponse> readByCuisineType(String cuisineType);

    Mono<RestaurantResponse> readByName(String name);

    Flux<RestaurantResponse> findByPriceRangeIn(List<PriceEnum> priceRange);

    Flux<RestaurantResponse> readByCity(String city);
}
