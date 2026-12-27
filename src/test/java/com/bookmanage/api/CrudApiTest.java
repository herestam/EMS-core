package com.bookmanage.api;

import com.bookmanage.repository.BookRepository;
import com.bookmanage.repository.MemberRepository;
import com.bookmanage.service.BookService;
import com.bookmanage.service.MemberService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrudApiTest {

    private HttpServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void startServer() throws IOException {
        ApiRouter api = new ApiRouter()
                .register("/api/books", new CrudApi<>("/api/books",
                        new BookResource(new BookService(new BookRepository()))))
                .register("/api/members", new CrudApi<>("/api/members",
                        new MemberResource(new MemberService(new MemberRepository()))));
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/", api);
        server.start();
        client = HttpClient.newHttpClient();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void performsBookCrud() throws Exception {
        String book = "{\"title\":\"Dune\",\"author\":\"Frank Herbert\",\"publisher\":\"Chilton\",\"year\":1965}";
        HttpResponse<String> created = send("POST", "/api/books", book);
        assertEquals(201, created.statusCode());
        assertTrue(created.body().contains("\"title\":\"Dune\""));

        long id = Long.parseLong(Json.parseObject(created.body()).get("id").toString());
        assertEquals(created.body(), send("GET", "/api/books/" + id, null).body());
        assertTrue(send("GET", "/api/books", null).body().startsWith("["));

        String updated = "{\"title\":\"Dune Messiah\",\"author\":\"Frank Herbert\",\"publisher\":\"Putnam\",\"year\":1969}";
        HttpResponse<String> replaced = send("PUT", "/api/books/" + id, updated);
        assertEquals(200, replaced.statusCode());
        assertTrue(replaced.body().contains("\"title\":\"Dune Messiah\""));

        assertEquals(200, send("DELETE", "/api/books/" + id, null).statusCode());
        assertEquals(404, send("GET", "/api/books/" + id, null).statusCode());
    }

    @Test
    void performsMemberCrud() throws Exception {
        String member = "{\"name\":\"Ada Lovelace\",\"email\":\"ada@example.com\",\"phoneNumber\":\"555-0101\"}";
        HttpResponse<String> created = send("POST", "/api/members", member);
        assertEquals(201, created.statusCode());

        long id = Long.parseLong(Json.parseObject(created.body()).get("id").toString());
        assertEquals(200, send("GET", "/api/members/" + id, null).statusCode());

        String updated = "{\"name\":\"Grace Hopper\",\"email\":\"grace@example.com\",\"phoneNumber\":\"555-0102\"}";
        HttpResponse<String> replaced = send("PUT", "/api/members/" + id, updated);
        assertEquals(200, replaced.statusCode());
        assertTrue(replaced.body().contains("\"name\":\"Grace Hopper\""));

        assertEquals(200, send("DELETE", "/api/members/" + id, null).statusCode());
        assertEquals(404, send("GET", "/api/members/" + id, null).statusCode());
    }

    @Test
    void returnsExpectedErrorCodes() throws Exception {
        assertEquals(404, send("GET", "/api/unknown", null).statusCode());
        assertEquals(405, send("PATCH", "/api/books", "{}").statusCode());
        assertEquals(400, send("GET", "/api/books/abc", null).statusCode());
        assertEquals(400, send("POST", "/api/books", "not json").statusCode());
        assertEquals(400, send("POST", "/api/books", "{\"title\":\"Dune\"}").statusCode());
        assertEquals(404, send("PUT", "/api/books/99",
                "{\"title\":\"Dune\",\"author\":\"Frank Herbert\",\"publisher\":\"Chilton\",\"year\":1965}")
                .statusCode());
        assertEquals(404, send("DELETE", "/api/members/99", null).statusCode());
    }

    @Test
    void escapesJsonStrings() throws Exception {
        String book = "{\"title\":\"A \\\"quote\\\" and \\n newline\",\"author\":\"A\\\\B\",\"publisher\":\"P\",\"year\":2000}";
        HttpResponse<String> created = send("POST", "/api/books", book);
        assertEquals(201, created.statusCode());
        assertEquals("A \"quote\" and \n newline", Json.parseObject(created.body()).get("title"));
        assertEquals("A\\B", Json.parseObject(created.body()).get("author"));
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path));
        if (body == null) {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            request.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
