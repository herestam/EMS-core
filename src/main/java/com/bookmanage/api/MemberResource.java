package com.bookmanage.api;

import com.bookmanage.model.Member;
import com.bookmanage.service.MemberService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class MemberResource implements CrudResource<Member> {

    private final MemberService service;

    public MemberResource(MemberService service) {
        this.service = Objects.requireNonNull(service, "service must not be null");
    }

    @Override
    public List<Member> findAll() {
        return service.getMembers();
    }

    @Override
    public Optional<Member> findById(long id) {
        return service.findMember(id);
    }

    @Override
    public Member create(Map<String, Object> fields) {
        return service.addMember(
                Json.string(fields, "name"),
                Json.string(fields, "email"),
                Json.string(fields, "phoneNumber"));
    }

    @Override
    public Optional<Member> update(long id, Map<String, Object> fields) {
        return service.updateMember(id,
                Json.string(fields, "name"),
                Json.string(fields, "email"),
                Json.string(fields, "phoneNumber"));
    }

    @Override
    public boolean delete(long id) {
        return service.removeMember(id);
    }

    @Override
    public String toJson(Member member) {
        return Json.object(Map.of(
                "id", String.valueOf(member.getId()),
                "name", Json.string(member.getName()),
                "email", Json.string(member.getEmail()),
                "phoneNumber", Json.string(member.getPhoneNumber())));
    }
}
