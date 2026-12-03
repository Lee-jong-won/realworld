package jongwon.realworld.application.follow;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.follow.provided.FollowFinder;
import jongwon.realworld.application.follow.provided.FollowRegister;
import jongwon.realworld.application.member.provided.MemberFinder;
import jongwon.realworld.application.follow.required.FollowRepository;
import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class FollowService implements FollowFinder, FollowRegister {

    private final MemberFinder memberFinder;
    private final FollowRepository followRepository;

    @Override
    public Optional<Follow> findFollow(String followingUsername, String followeeUsername) {
        return followRepository.findByFollowerAndFollowee(
                memberFinder.findByUsername(followingUsername),
                memberFinder.findByUsername(followeeUsername));
    }

    @Override
    public Follow follow(String followingUsername, String followeeUsername) {
        Member followingMember = memberFinder.findByUsername(followingUsername);
        Member followeeMember = memberFinder.findByUsername(followeeUsername);

        Follow follow = new Follow(followingMember, followeeMember);

        return followRepository.save(follow);
    }

    @Override
    public Member unFollow(String followingUsername, String followeeUsername) {
        Follow follow = findFollow(followingUsername, followeeUsername).orElseThrow(
                () -> new IllegalArgumentException("Follow가 존재하지 않습니다.")
        );
        followRepository.delete(follow);
        return follow.getFollowee();
    }
}
