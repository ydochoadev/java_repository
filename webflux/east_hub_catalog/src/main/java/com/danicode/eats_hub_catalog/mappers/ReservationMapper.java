package com.danicode.eats_hub_catalog.mappers;

import com.danicode.eats_hub_catalog.collections.ReservationCollection;
import com.danicode.eats_hub_catalog.dtos.requests.ReservationRequest;
import com.danicode.eats_hub_catalog.dtos.responses.ReservationResponse;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    // Ejemplo: 2025-06-16,15:30
    @Mapping(target = "dateTime", expression = "java(collection.getDate()+\",\"+collection.getTime())")
    ReservationResponse toResponse(ReservationCollection collection);

    @Mapping(target = "notes", source = "comment", defaultValue = "")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "date", ignore = true)
    @Mapping(target = "time", ignore = true)
    @Mapping(target = "status", ignore = true)
    ReservationCollection toCollection(ReservationRequest request);

    default Flux<ReservationResponse> toResponseFlux(Flux<ReservationCollection> collections) {
        return collections.map(this::toResponse);
    }

    default Mono<ReservationResponse> toResponseMono(Mono<ReservationCollection> collection) {
        return collection.map(this::toResponse);
    }

    default Flux<ReservationCollection> toCollectionFlux(Flux<ReservationRequest> requests) {
        return requests.map(this::toCollection);
    }

    default Mono<ReservationCollection> toCollectionMono(Mono<ReservationRequest> request) {
        return request.map(this::toCollection);
    }

    default String extractDate(String dataTime) {
        return dataTime.split(",")[0];
    }

    default String extractTime(String dataTime) {
        return dataTime.split(",")[1];
    }

    @AfterMapping
    default void splitDateTime(ReservationRequest request, @MappingTarget ReservationCollection collection) {
        if (Objects.nonNull(request.getDateTime()) && request.getDateTime().contains(",")) {
            String[] dateTimeArray = request.getDateTime().split(",");
            collection.setDate(dateTimeArray[0].trim());
            collection.setTime(dateTimeArray[1].trim());
        }
    }
}
