package jongwon.realworld.adapter.webapi.dto;

import jongwon.realworld.application.member.required.query.MemberView;
import jongwon.realworld.domain.member.Member;

public record ProfileResponse(String username, String bio, String image, boolean following) {

  public static ProfileResponse of(Member member, boolean following) {
    return new ProfileResponse(
        member.getUsername(),
        member.getBio(),
        member.getImage() != null ? member.getImage().getUrl() : null,
        following);
  }

  public static ProfileResponse of(MemberView memberView){
    return new ProfileResponse(
            memberView.username(),
            memberView.bio(),
            memberView.image(),
            memberView.following()
    );
  }
}
