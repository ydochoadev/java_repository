package com.danicode.eats_hub_catalog.routes;

import com.danicode.eats_hub_catalog.handlers.RestaurantCatalogHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RestaurantCatalogRoute {

    private final static String BASE_URL = "/catalog/restaurants";
    private final static String BY_NAME = BASE_URL + "/{name}";

    @Bean
    public RouterFunction<ServerResponse> routes(RestaurantCatalogHandler restaurantCatalogHandler) {
        return route()
                .GET(BY_NAME, restaurantCatalogHandler::getRestaurantByName)
                .GET(BASE_URL, request -> {
                    if (request.queryParam("cousinType").isPresent()) {
                        return restaurantCatalogHandler.getRestaurantByCousinType(request);
                    }
                    if (request.queryParam("min").isPresent() && request.queryParam("max").isPresent()) {
                        return restaurantCatalogHandler.getRestaurantsBetweenPrice(request);
                    }
                    if (request.queryParam("city").isPresent()) {
                        return restaurantCatalogHandler.getRestaurantByCity(request);
                    }
                    return restaurantCatalogHandler.getAllRestaurants(request);
                })
                .build();
    }
}
