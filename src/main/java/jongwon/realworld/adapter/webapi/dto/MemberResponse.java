package jongwon.realworld.adapter.webapi.dto;

import jongwon.realworld.domain.member.Member;

public record MemberResponse(String email,
                             String token,
                             String username,
                             String bio,
                             String image) {

    public static MemberResponse of(Member member, String token){
        return new MemberResponse(
                member.getEmail().address(),
                token,
                member.getUsername(),
                member.getBio(),
                member.getImage() != null ? member.getImage().url() : null);
    }

    public static MemberResponse of(Member member){
        return of(member, null);
    }

}
