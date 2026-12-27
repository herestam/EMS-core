package com.bookmanage.model;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public final class Book {

    private static final AtomicLong ID_GENERATOR = new AtomicLong(1);

    private final Long id;
    private final String title;
    private final String author;
    private final String publisher;
    private final int year;

    public Book(String title, String author, String publisher, int year) {
        this(ID_GENERATOR.getAndIncrement(), title, author, publisher, year);
    }

    public Book(long id, String title, String author, String publisher, int year) {
        this.id = id;
        this.title = Objects.requireNonNull(title, "title must not be null");
        this.author = Objects.requireNonNull(author, "author must not be null");
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
        this.year = year;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getPublisher() {
        return publisher;
    }

    public int getYear() {
        return year;
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", publisher='" + publisher + '\'' +
                ", year=" + year +
                '}';
    }
}