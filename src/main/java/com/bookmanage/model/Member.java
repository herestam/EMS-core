package com.bookmanage.model;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public final class Member {

    private static final AtomicLong ID_GENERATOR = new AtomicLong(1);

    private final Long id;
    private final String name;
    private final String email;
    private final String phoneNumber;

    public Member(String name, String email, String phoneNumber) {
        this(ID_GENERATOR.getAndIncrement(), name, email, phoneNumber);
    }

    public Member(long id, String name, String email, String phoneNumber) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.phoneNumber = Objects.requireNonNull(phoneNumber, "phoneNumber must not be null");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}