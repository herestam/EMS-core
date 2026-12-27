package com.bookmanage;

import com.bookmanage.api.ApiRouter;
import com.bookmanage.api.BookResource;
import com.bookmanage.api.CrudApi;
import com.bookmanage.api.HealthApi;
import com.bookmanage.api.MemberResource;
import com.bookmanage.repository.BookRepository;
import com.bookmanage.repository.MemberRepository;
import com.bookmanage.service.BookService;
import com.bookmanage.service.MemberService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(
                Math.max(2, Runtime.getRuntime().availableProcessors())));

        BookService bookService = new BookService(new BookRepository());
        MemberService memberService = new MemberService(new MemberRepository());
        ApiRouter api = new ApiRouter()
                .register("/api/health", new HealthApi())
                .register("/api/books", new CrudApi<>("/api/books", new BookResource(bookService)))
                .register("/api/members", new CrudApi<>("/api/members", new MemberResource(memberService)));
        server.createContext("/api/", api);
        server.start();
        System.out.printf("Book Management API is available at http://localhost:%d/api/%n", port);
    }
}
