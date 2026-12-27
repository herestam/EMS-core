package com.bookmanage.repository;

import com.bookmanage.model.Book;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Objects;

public final class BookRepository implements BaseRepository<Book> {

    private final Map<Long, Book> booksById = new HashMap<>();

    @Override
    public Book save(Book book) {
        Objects.requireNonNull(book, "book must not be null");
        booksById.put(book.getId(), book);
        return book;
    }

    @Override
    public Optional<Book> findById(long id) {
        return Optional.ofNullable(booksById.get(id));
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(booksById.values());
    }

    @Override
    public boolean deleteById(long id) {
        return booksById.remove(id) != null;
    }
}