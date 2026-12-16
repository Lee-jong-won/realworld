package jongwon.realworld.application.follow;

import jongwon.realworld.application.follow.provided.FollowFinder;
import jongwon.realworld.application.follow.required.FollowRepository;
import jongwon.realworld.application.member.provided.MemberFinder;
import jongwon.realworld.domain.follow.Follow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FollowQueryService implements FollowFinder {

  private final FollowRepository followRepository;
  private final MemberFinder memberFinder;

  @Override
  public Optional<Follow> findFollow(String followingUsername, String followeeUsername) {
    return followRepository.findByFollowerAndFollowee(
        memberFinder.findByUsername(followingUsername),
        memberFinder.findByUsername(followeeUsername));
  }

  @Override
  public Optional<Follow> findFollow(Long followerId, Long followeeId) {
    return followRepository.findByFollowerIdAndFolloweeId(followerId, followeeId);
  }
}
