package jongwon.realworld.adapter.webapi;

import jongwon.realworld.adapter.security.LoginMember;
import jongwon.realworld.adapter.webapi.dto.ProfileResponse;
import jongwon.realworld.application.provided.follow.FollowFinder;
import jongwon.realworld.application.provided.follow.FollowRegister;
import jongwon.realworld.application.provided.member.MemberFinder;
import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class FollowApi {

    private final FollowRegister followRegister;
    private final FollowFinder followFinder;
    private final MemberFinder memberFinder;

    @GetMapping("/api/profiles/{username}")
    public ProfileResponse getProfile(@LoginMember Member member,
                                      @PathVariable("username") String username){
        Member targetMember = memberFinder.findByUsername(username);
        boolean following = followFinder.findFollow(member.getUsername(), targetMember.getUsername()).isPresent();
        return ProfileResponse.of(targetMember, following);
    }

    @PostMapping("/api/profiles/{username}/follow")
    public ProfileResponse followUser(@LoginMember Member member,
                                      @PathVariable("username") String username){
        Follow follow = followRegister.follow(member.getUsername(), username);
        return ProfileResponse.of(follow.getFollowee(), true);
    }

    @DeleteMapping("/api/profiles/{username}/follow")
    public ProfileResponse unfollowUser(@LoginMember Member member,
                                        @PathVariable("username") String username){
        Member unfollowedMember = followRegister.unFollow(member.getUsername(), username);
        return ProfileResponse.of(unfollowedMember, false);
    }
}
