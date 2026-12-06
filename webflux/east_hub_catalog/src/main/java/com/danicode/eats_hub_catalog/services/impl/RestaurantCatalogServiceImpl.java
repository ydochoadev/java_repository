package com.danicode.eats_hub_catalog.services.impl;

import com.danicode.eats_hub_catalog.collections.RestaurantCollection;
import com.danicode.eats_hub_catalog.enums.PriceEnum;
import com.danicode.eats_hub_catalog.repositories.RestaurantRepository;
import com.danicode.eats_hub_catalog.services.definitions.RestaurantCatalogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RestaurantCatalogServiceImpl implements RestaurantCatalogService {

    private final RestaurantRepository repository;

    @Override
    public Flux<RestaurantCollection> findByPriceRangeIn(List<PriceEnum> priceRange) {
        return this.repository.findByPriceRangeIn(priceRange)
                .switchIfEmpty(Flux.empty().cast(RestaurantCollection.class).doOnSubscribe(subscription ->
                        log.info("Restaurants is empty")));
    }

    @Override
    public Flux<RestaurantCollection> readAllRestaurants() {
        return repository.findAll();
    }

    @Override
    public Flux<RestaurantCollection> readByCuisineType(String cuisineType) {
        return this.repository.findByCuisineType(cuisineType)
                .doOnSubscribe(subscription -> log.info("Init search with param: {}", cuisineType))
                .doOnNext(restaurantCollection ->
                        log.info("Search result: {}", restaurantCollection.getName()))
                .onErrorResume(throwable -> {
                    log.error(throwable.getMessage(), throwable.getMessage());
                    return Flux.empty();
                });
    }

    @Override
    public Flux<RestaurantCollection> readByName(String name) {
        return this.repository.findByNameStartingWithIgnoreCase(name)
                .doOnSubscribe(subscription -> log.info("Init search start with param: {}", name))
                .doOnComplete(() -> log.info("Search finish with param: {}", name)).onErrorResume(throwable -> {
                    log.error(throwable.getMessage(), throwable.getMessage());
                    return Flux.empty();
                });
    }

    @Override
    public Flux<RestaurantCollection> readByCity(String city) {
        return this.repository.findByAddressCity(city)
                .doOnNext(restaurant ->
                        log.info("Found restaurant in city: {} with name {}", city, restaurant.getName()))
                .onErrorResume(throwable -> {
                    log.error(throwable.getMessage(), throwable.getMessage());
                    return Flux.empty();
                });
    }
}
