package com.danicode.eats_hub_catalog.services.impl;

import com.danicode.eats_hub_catalog.dtos.responses.RestaurantResponse;
import com.danicode.eats_hub_catalog.enums.PriceEnum;
import com.danicode.eats_hub_catalog.mappers.RestaurantMapper;
import com.danicode.eats_hub_catalog.services.definitions.RestaurantBusinessService;
import com.danicode.eats_hub_catalog.services.definitions.RestaurantCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class RestaurantBusinessServiceImpl implements RestaurantBusinessService {
    private static final Logger logger = Logger.getLogger(RestaurantBusinessServiceImpl.class.getName());

    private final RestaurantCatalogService restaurantCatalogService;
    private final RestaurantMapper restaurantMapper;

    @Override
    public Flux<RestaurantResponse> readAllRestaurants() {
        logger.info("Read all restaurants");

        return this.restaurantCatalogService.readAllRestaurants()
                .transform(this.restaurantMapper::toFluxRestaurantResponse)
                .doOnComplete(() -> logger.log(Level.INFO, "Restaurants read completed"));
    }

    @Override
    public Flux<RestaurantResponse> readByCuisineType(String cuisineType) {
        logger.info("Reading restaurant by cuisine type: " + cuisineType);

        return this.restaurantCatalogService.readByCuisineType(cuisineType)
                .transform(this.restaurantMapper::toFluxRestaurantResponse)
                .doOnComplete(() -> logger.log(Level.INFO, "Reading restaurant by cuisine type completed"));
    }

    @Override
    public Mono<RestaurantResponse> readByName(String name) {
        logger.info("Reading restaurant by name: " + name);

        return this.restaurantCatalogService.readByName(name)
                .transform(this.restaurantMapper::toMonoRestaurantResponse)
                .doOnSuccess(restaurantResponse -> {
                    if (Objects.isNull(restaurantResponse)) {
                        logger.log(Level.WARNING, "Restaurant with name " + name + " not found");
                    } else {
                        logger.log(Level.INFO, "Reading restaurant by name completed");
                    }
                });
    }

    @Override
    public Flux<RestaurantResponse> findByPriceRangeIn(List<PriceEnum> priceRange) {
        logger.info("Finding restaurant by price range: " + priceRange);

        return this.restaurantCatalogService.findByPriceRangeIn(priceRange)
                .transform(this.restaurantMapper::toFluxRestaurantResponse)
                .doOnComplete(() -> logger.log(Level.INFO, "Finding restaurant by price range completed"));
    }

    @Override
    public Flux<RestaurantResponse> readByCity(String city) {
        logger.info("Reading restaurant by city: " + city);

        return this.restaurantCatalogService.readByCity(city)
                .transform(this.restaurantMapper::toFluxRestaurantResponse)
                .doOnComplete(() -> logger.log(Level.INFO, "Reading restaurant by city completed"));
    }
}
