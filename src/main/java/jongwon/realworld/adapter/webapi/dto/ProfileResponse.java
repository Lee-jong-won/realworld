package jongwon.realworld.adapter.webapi.dto;

import jongwon.realworld.domain.member.Member;

public record ProfileResponse(String username,
                              String bio,
                              String image,
                              boolean following) {

    public static ProfileResponse of(Member member, boolean following){
        return new ProfileResponse(member.getUsername(),
                member.getBio(),
                member.getImage() != null ? member.getImage().getUrl() : null,
                following);
    }


}
