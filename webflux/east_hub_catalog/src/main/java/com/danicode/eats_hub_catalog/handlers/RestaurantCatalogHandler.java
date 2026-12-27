package com.danicode.eats_hub_catalog.handlers;

import com.danicode.eats_hub_catalog.dtos.responses.RestaurantResponse;
import com.danicode.eats_hub_catalog.enums.PriceEnum;
import com.danicode.eats_hub_catalog.services.definitions.RestaurantBusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class RestaurantCatalogHandler {
    private final RestaurantBusinessService restaurantBusinessService;

    public Mono<ServerResponse> getAllRestaurants(ServerRequest serverRequest) {
        final var restaurantsFlux = this.restaurantBusinessService.readAllRestaurants();

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(restaurantsFlux, RestaurantResponse.class)
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> getRestaurantByName(ServerRequest serverRequest) {
        final var restaurantName = serverRequest.pathVariable("name");
        final var monoResponse = this.restaurantBusinessService.readByName(restaurantName);

        return monoResponse
                .flatMap(restaurantResponse -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(restaurantResponse))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> getRestaurantByCousinType(ServerRequest serverRequest) {
        final var cousinType = serverRequest.queryParam("cousinType").orElse(null);
        if (Objects.isNull(cousinType)) return ServerResponse.badRequest().bodyValue("cousinType is null");
        final var fluxResponse = this.restaurantBusinessService.readByCuisineType(cousinType);

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(fluxResponse, RestaurantResponse.class)
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> getRestaurantsBetweenPrice(ServerRequest serverRequest) {
        final String cousinTypes = serverRequest.queryParam("cousinType").orElse(null); // EXPENSIVE, CHEAP...
        if (Objects.isNull(cousinTypes)) return ServerResponse.badRequest().bodyValue("cousinType is required");
        final List<PriceEnum> typeList = Arrays.stream(cousinTypes.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .map(PriceEnum::valueOf)
                .toList();

        final var fluxResponse = this.restaurantBusinessService.findByPriceRangeIn(typeList);

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(fluxResponse, RestaurantResponse.class)
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> getRestaurantByCity(ServerRequest serverRequest) {
        final String city = serverRequest.queryParam("city").orElse(null);
        if (Objects.isNull(city)) return ServerResponse.badRequest().bodyValue("city is required");
        final var fluxResponse = this.restaurantBusinessService.readByCity(city);

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(fluxResponse, RestaurantResponse.class)
                .switchIfEmpty(ServerResponse.notFound().build());
    }
}
