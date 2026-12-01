package jongwon.realworld.application.provided;

import jakarta.transaction.Transactional;
import jongwon.realworld.application.required.FollowRepository;
import jongwon.realworld.application.required.MemberRepository;
import jongwon.realworld.domain.Email;
import jongwon.realworld.domain.Follow;
import jongwon.realworld.domain.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class FollowService implements FollowChecker, FollowRegister {

    private final MemberRepository memberRepository;
    private final FollowRepository followRepository;

    @Override
    public boolean isFollowing(String loginEmail, String targetEmail) {
        return followRepository.findByFollowerAndFollowee(findMember(loginEmail), findMember(targetEmail)).isPresent();
    }

    @Override
    public boolean isFollowed(String loginEmail, String targetEmail) {
        return followRepository.findByFollowerAndFollowee(findMember(targetEmail), findMember(loginEmail)).isPresent();
    }

    @Override
    public Follow follow(String loginEmail, String targetEmail) {
        Member loginMember = findMember(loginEmail);
        Member targetMember = findMember(targetEmail);

        Follow follow = Follow.follow(loginMember, targetMember);

        return followRepository.save(follow);
    }

    @Override
    public void unFollow(String loginEmail, String targetEmail) {
        Member loginMember = findMember(loginEmail);
        Member targetMember = findMember(targetEmail);

        Follow follow = findFollow(loginMember, targetMember);

        followRepository.removeById(follow.getId());
    }

    private Member findMember(String email){
        return memberRepository.findByEmail(new Email(email)).orElseThrow(
                () -> new IllegalArgumentException("유저가 존재하지 않습니다.")
        );
    }

    private Follow findFollow(Member follower, Member followee){
        return followRepository.findByFollowerAndFollowee(follower, followee).orElseThrow(
                () -> new IllegalArgumentException("팔로우 내역이 존재하지 않습니다.")
        );
    }
}
