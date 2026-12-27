package com.danicode.eats_hub_catalog.routes;

import com.danicode.eats_hub_catalog.handlers.RestaurantCatalogHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RestaurantCatalogRoute {

    private final static String BY_NAME = "/{name}";

    @Bean
    public RouterFunction<ServerResponse> routes(RestaurantCatalogHandler restaurantCatalogHandler) {
        return route()
                .path("restaurants", builder -> builder
                        .GET(BY_NAME, restaurantCatalogHandler::getRestaurantByName)
                        .GET("", request -> {
                            if (request.queryParam("cousinType").isPresent()) {
                                return restaurantCatalogHandler.getRestaurantByCousinType(request);
                            }
                            if (request.queryParam("prices").isPresent()) {
                                return restaurantCatalogHandler.getRestaurantsBetweenPrice(request);
                            }
                            if (request.queryParam("city").isPresent()) {
                                return restaurantCatalogHandler.getRestaurantByCity(request);
                            }
                            return restaurantCatalogHandler.getAllRestaurants(request);
                        })
                )
                .build();
    }
}
