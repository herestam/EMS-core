package com.bookmanage.api;

import com.bookmanage.repository.Database;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

public final class HealthApi implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            ApiResponses.error(exchange, 405, "Method Not Allowed");
            return;
        }
        try (Connection connection = Database.getConnection()) {
            if (!connection.isValid(2)) {
                ApiResponses.error(exchange, 503, "Database is not available");
                return;
            }
            ApiResponses.send(exchange, 200,
                    Json.object(Map.of("status", Json.string("ok"),
                            "database", Json.string("connected"))));
        } catch (SQLException exception) {
            ApiResponses.error(exchange, 503, "Database is not available");
        }
    }
}
