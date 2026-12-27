package com.bookmanage.service;

import com.bookmanage.model.Member;
import com.bookmanage.repository.BaseRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class MemberService {

    private final BaseRepository<Member> memberRepository;

    public MemberService(BaseRepository<Member> memberRepository) {
        this.memberRepository = Objects.requireNonNull(memberRepository, "memberRepository must not be null");
    }

    public Member addMember(String name, String email, String phoneNumber) {
        return memberRepository.save(new Member(name, email, phoneNumber));
    }

    public Optional<Member> findMember(long id) {
        return memberRepository.findById(id);
    }

    public Optional<Member> updateMember(long id, String name, String email, String phoneNumber) {
        if (memberRepository.findById(id).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(memberRepository.save(new Member(id, name, email, phoneNumber)));
    }

    public List<Member> getMembers() {
        return memberRepository.findAll();
    }

    public boolean removeMember(long id) {
        return memberRepository.deleteById(id);
    }
}