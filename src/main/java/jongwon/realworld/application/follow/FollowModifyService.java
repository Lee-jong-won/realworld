package jongwon.realworld.application.follow;

import jakarta.transaction.Transactional;
import java.util.Optional;
import jongwon.realworld.application.follow.provided.FollowFinder;
import jongwon.realworld.application.follow.provided.FollowRegister;
import jongwon.realworld.application.follow.required.FollowRepository;
import jongwon.realworld.application.member.provided.MemberFinder;
import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.domain.member.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class FollowModifyService implements FollowRegister {

  private final FollowFinder followFinder;
  private final FollowRepository followRepository;
  private final MemberFinder memberFinder;

  @Override
  public Follow follow(String followingUsername, String followeeUsername) {
    Member followingMember = memberFinder.findByUsername(followingUsername);
    Member followeeMember = memberFinder.findByUsername(followeeUsername);

    Follow follow = new Follow(followingMember, followeeMember);

    return followRepository.save(follow);
  }

  @Override
  public Member unFollow(String followingUsername, String followeeUsername) {
    Follow follow =
        followFinder.findFollow(followingUsername, followeeUsername)
            .orElseThrow(() -> new IllegalArgumentException("Follow가 존재하지 않습니다."));
    followRepository.delete(follow);
    return follow.getFollowee();
  }
}
