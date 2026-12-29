package com.danicode.eats_hub_catalog.handlers;

import com.danicode.eats_hub_catalog.exceptions.BusinessException;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

import static com.danicode.eats_hub_catalog.constants.ErrorConstants.*;

@RequiredArgsConstructor
@Configuration
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalErrorHandler implements ErrorWebExceptionHandler {

    private static final Logger logger = Logger.getLogger(GlobalErrorHandler.class.getName());
    // Mapear los errores para el cliente
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        logger.warning("Global error occurred: " + ex.getMessage());
        HttpStatus status;
        String message;
        String errorType;

        if (ex instanceof ValidationException) {
            status = HttpStatus.BAD_REQUEST;
            message = ex.getMessage();
            errorType = ERROR_TYPE_VALIDATION;
        } else if (ex instanceof BusinessException) {
            status = HttpStatus.UNPROCESSABLE_CONTENT;
            message = ex.getMessage();
            errorType = ERROR_TYPE_BUSINESS;
        } else if (Objects.nonNull(ex.getMessage()) && ex.getMessage().contains(ERROR_MESSAGE_RESTAURANT_NOT_FOUND)) {
            status = HttpStatus.NOT_FOUND;
            message = ERROR_MESSAGE_RESTAURANT_NOT_FOUND;
            errorType = ERROR_TYPE_NOT_FOUND;
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            message = ERROR_MESSAGE_UNEXPECTED;
            errorType = ERROR_TYPE_INTERNAL;
        }

        Map<String, Object> errorResponse = new HashMap<>();

        errorResponse.put(RESPONSE_KEY_TIMESTAMP, LocalDateTime.now().toString());
        errorResponse.put(RESPONSE_KEY_PATH, exchange.getRequest().getPath().value());
        errorResponse.put(RESPONSE_KEY_STATUS, status.value());
        errorResponse.put(RESPONSE_KEY_ERROR, status.getReasonPhrase());
        errorResponse.put(RESPONSE_KEY_MESSAGE, message);
        errorResponse.put(RESPONSE_KEY_ERROR_TYPE, errorType);
        // exchange => respuesta al cliente
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            final var bytes = objectMapper.writeValueAsBytes(errorResponse);
            final var buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            logger.severe("Error while writing response: " + e);
            return Mono.error(e);
        }
    }
}
