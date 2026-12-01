package jongwon.realworld.adapter.webapi.dto;

import jongwon.realworld.domain.Member;

public record MemberRegisterResponse(String email,
                                     String token,
                                     String username,
                                     String bio,
                                     String image) {

    public static MemberRegisterResponse of(Member member, String token){
        return new MemberRegisterResponse(
                member.getEmail().address(),
                token,
                member.getUsername(),
                member.getBio(),
                member.getImage() != null ? member.getImage().url() : null);
    }

    public static MemberRegisterResponse of(Member member){
        return of(member, null);
    }

}
