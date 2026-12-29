package jongwon.realworld.adapter.webapi.dto;

import jongwon.realworld.application.member.required.query.MemberView;

public record ProfileResponse(String username, String bio, String image, boolean following) {

  public static ProfileResponse of(MemberView memberView) {
    return new ProfileResponse(
        memberView.username(), memberView.bio(), memberView.image(), memberView.following());
  }
}
