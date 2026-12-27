package com.bookmanage.repository;

import com.bookmanage.model.Book;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookRepositoryTest {

    private final BookRepository repository = new BookRepository();

    @Test
    void savesFindsAndDeletesBook() {
        Book book = new Book("Dune", "Frank Herbert", "Chilton", 1965);

        assertSame(book, repository.save(book));
        assertEquals(book, repository.findById(book.getId()).orElseThrow());
        assertEquals(1, repository.findAll().size());
        assertTrue(repository.deleteById(book.getId()));
        assertFalse(repository.findById(book.getId()).isPresent());
    }
}