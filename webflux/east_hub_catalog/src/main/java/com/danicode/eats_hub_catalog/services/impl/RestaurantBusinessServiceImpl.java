package com.danicode.eats_hub_catalog.services.impl;

import com.danicode.eats_hub_catalog.dtos.responses.RestaurantResponse;
import com.danicode.eats_hub_catalog.enums.PriceEnum;
import com.danicode.eats_hub_catalog.mappers.RestaurantMapper;
import com.danicode.eats_hub_catalog.repositories.RestaurantRepository;
import com.danicode.eats_hub_catalog.services.definitions.RestaurantBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RestaurantBusinessServiceImpl implements RestaurantBusinessService {
    private final RestaurantRepository restaurantRepository;
    private final RestaurantMapper restaurantMapper;

    @Override
    public Flux<RestaurantResponse> readAllRestaurants() {
        return null;
    }

    @Override
    public Flux<RestaurantResponse> readByCuisineType(String cuisineType) {
        return null;
    }

    @Override
    public Mono<RestaurantResponse> readByName(String name) {
        return null;
    }

    @Override
    public Flux<RestaurantResponse> findByPriceRangeIn(List<PriceEnum> priceRange) {
        return null;
    }

    @Override
    public Flux<RestaurantResponse> readByCity(String city) {
        return null;
    }
}
