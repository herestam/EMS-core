package com.bookmanage.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CrudApi<T> implements HttpHandler {

    private final String prefix;
    private final CrudResource<T> resource;

    public CrudApi(String prefix, CrudResource<T> resource) {
        this.prefix = Objects.requireNonNull(prefix, "prefix must not be null");
        this.resource = Objects.requireNonNull(resource, "resource must not be null");
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String remainder = exchange.getRequestURI().getPath().substring(prefix.length());
            if (remainder.isEmpty()) {
                handleCollection(exchange);
            } else if (remainder.startsWith("/") && remainder.indexOf('/', 1) < 0) {
                handleItem(exchange, parseId(remainder.substring(1)));
            } else {
                ApiResponses.error(exchange, 404, "Not Found");
            }
        } catch (ApiException exception) {
            ApiResponses.error(exchange, exception.status(), exception.getMessage());
        } catch (IllegalArgumentException exception) {
            ApiResponses.error(exchange, 400, exception.getMessage());
        }
    }

    private void handleCollection(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestMethod()) {
            case "GET" -> {
                List<String> items = new ArrayList<>();
                for (T entity : resource.findAll()) {
                    items.add(resource.toJson(entity));
                }
                ApiResponses.send(exchange, 200, Json.array(items));
            }
            case "POST" -> {
                T created = resource.create(Json.parseObject(readBody(exchange)));
                ApiResponses.send(exchange, 201, resource.toJson(created));
            }
            default -> ApiResponses.error(exchange, 405, "Method Not Allowed");
        }
    }

    private void handleItem(HttpExchange exchange, long id) throws IOException {
        switch (exchange.getRequestMethod()) {
            case "GET" -> {
                T entity = resource.findById(id)
                        .orElseThrow(() -> new ApiException(404, "Not Found"));
                ApiResponses.send(exchange, 200, resource.toJson(entity));
            }
            case "PUT" -> {
                T updated = resource.update(id, Json.parseObject(readBody(exchange)))
                        .orElseThrow(() -> new ApiException(404, "Not Found"));
                ApiResponses.send(exchange, 200, resource.toJson(updated));
            }
            case "DELETE" -> {
                if (!resource.delete(id)) {
                    ApiResponses.error(exchange, 404, "Not Found");
                    return;
                }
                ApiResponses.send(exchange, 200, "{\"deleted\":true}");
            }
            default -> ApiResponses.error(exchange, 405, "Method Not Allowed");
        }
    }

    private static long parseId(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new ApiException(400, "Invalid id: " + value);
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (var input = exchange.getRequestBody()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
    }
}
