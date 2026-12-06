package com.danicode.eats_hub_catalog.services.definitions;

import com.danicode.eats_hub_catalog.collections.RestaurantCollection;
import com.danicode.eats_hub_catalog.enums.PriceEnum;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface RestaurantCatalogService {

    Flux<RestaurantCollection> readAllRestaurants();

    Flux<RestaurantCollection> readByCuisineType(String cuisineType);

    Mono<RestaurantCollection> readByName(String name);

    Flux<RestaurantCollection> findByPriceRangeIn(List<PriceEnum> priceRange);

    Flux<RestaurantCollection> readByCity(String city);
}
