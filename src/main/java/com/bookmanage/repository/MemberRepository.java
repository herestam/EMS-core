package com.bookmanage.repository;

import com.bookmanage.model.Member;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class MemberRepository implements BaseRepository<Member> {

    private final Map<Long, Member> membersById = new HashMap<>();

    @Override
    public Member save(Member member) {
        Objects.requireNonNull(member, "member must not be null");
        membersById.put(member.getId(), member);
        return member;
    }

    @Override
    public Optional<Member> findById(long id) {
        return Optional.ofNullable(membersById.get(id));
    }

    @Override
    public List<Member> findAll() {
        return new ArrayList<>(membersById.values());
    }

    @Override
    public boolean deleteById(long id) {
        return membersById.remove(id) != null;
    }
}