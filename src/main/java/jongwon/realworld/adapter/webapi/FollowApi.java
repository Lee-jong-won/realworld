package jongwon.realworld.adapter.webapi;

import jongwon.realworld.adapter.security.authenticate.LoginMember;
import jongwon.realworld.adapter.webapi.dto.ProfileResponse;
import jongwon.realworld.application.follow.provided.FollowRegister;
import jongwon.realworld.application.member.provided.MemberFinder;
import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class FollowApi {

  private final FollowRegister followRegister;
  private final MemberFinder memberFinder;

  @GetMapping("/api/profiles/{username}")
  public ProfileResponse getProfile(
      @LoginMember Member member, @PathVariable("username") String username) {
    return ProfileResponse.of(memberFinder.findMemberViewByUsername(username, member.getId()));
  }

  @PostMapping("/api/profiles/{username}/follow")
  public ProfileResponse followUser(
      @LoginMember Member member, @PathVariable("username") String username) {
    Follow follow = followRegister.follow(member.getUsername(), username);
    return ProfileResponse.of(
        memberFinder.findMemberViewByUsername(follow.getFollowee().getUsername(), member.getId()));
  }

  @DeleteMapping("/api/profiles/{username}/follow")
  public ProfileResponse unfollowUser(
      @LoginMember Member member, @PathVariable("username") String username) {
    Member unfollowedMember = followRegister.unFollow(member.getUsername(), username);
    return ProfileResponse.of(
        memberFinder.findMemberViewByUsername(unfollowedMember.getUsername(), member.getId()));
  }
}
