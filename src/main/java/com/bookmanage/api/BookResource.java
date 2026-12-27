package com.bookmanage.api;

import com.bookmanage.model.Book;
import com.bookmanage.service.BookService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class BookResource implements CrudResource<Book> {

    private final BookService service;

    public BookResource(BookService service) {
        this.service = Objects.requireNonNull(service, "service must not be null");
    }

    @Override
    public List<Book> findAll() {
        return service.getBooks();
    }

    @Override
    public Optional<Book> findById(long id) {
        return service.findBook(id);
    }

    @Override
    public Book create(Map<String, Object> fields) {
        return service.addBook(
                Json.string(fields, "title"),
                Json.string(fields, "author"),
                Json.string(fields, "publisher"),
                Json.integer(fields, "year"));
    }

    @Override
    public Optional<Book> update(long id, Map<String, Object> fields) {
        return service.updateBook(id,
                Json.string(fields, "title"),
                Json.string(fields, "author"),
                Json.string(fields, "publisher"),
                Json.integer(fields, "year"));
    }

    @Override
    public boolean delete(long id) {
        return service.removeBook(id);
    }

    @Override
    public String toJson(Book book) {
        return Json.object(Map.of(
                "id", String.valueOf(book.getId()),
                "title", Json.string(book.getTitle()),
                "author", Json.string(book.getAuthor()),
                "publisher", Json.string(book.getPublisher()),
                "year", String.valueOf(book.getYear())));
    }
}
