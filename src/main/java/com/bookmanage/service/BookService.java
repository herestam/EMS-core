package com.bookmanage.service;

import com.bookmanage.model.Book;
import com.bookmanage.repository.BaseRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class BookService {

    private final BaseRepository<Book> bookRepository;

    public BookService(BaseRepository<Book> bookRepository) {
        this.bookRepository = Objects.requireNonNull(bookRepository, "bookRepository must not be null");
    }

    public Book addBook(String title, String author, String publisher, int year) {
        return bookRepository.save(new Book(title, author, publisher, year));
    }

    public Optional<Book> findBook(long id) {
        return bookRepository.findById(id);
    }

    public Optional<Book> updateBook(long id, String title, String author, String publisher, int year) {
        if (bookRepository.findById(id).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(bookRepository.save(new Book(id, title, author, publisher, year)));
    }

    public List<Book> getBooks() {
        return bookRepository.findAll();
    }

    public boolean removeBook(long id) {
        return bookRepository.deleteById(id);
    }
}