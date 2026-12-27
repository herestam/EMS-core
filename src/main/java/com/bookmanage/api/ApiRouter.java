package com.bookmanage.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class ApiRouter implements HttpHandler {

    private final Map<String, HttpHandler> handlers = new LinkedHashMap<>();

    public ApiRouter register(String prefix, HttpHandler handler) {
        Objects.requireNonNull(prefix, "prefix must not be null");
        Objects.requireNonNull(handler, "handler must not be null");
        handlers.put(prefix, handler);
        return this;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        for (var entry : handlers.entrySet()) {
            String prefix = entry.getKey();
            if (path.equals(prefix) || path.startsWith(prefix + "/")) {
                entry.getValue().handle(exchange);
                return;
            }
        }
        ApiResponses.error(exchange, 404, "No handler is registered for " + path);
    }
}
