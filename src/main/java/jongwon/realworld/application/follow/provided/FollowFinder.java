package jongwon.realworld.application.follow.provided;

import java.util.Optional;
import jongwon.realworld.domain.follow.Follow;

public interface FollowFinder {
  Optional<Follow> findFollow(String followingUsername, String followeeUsername);

  Optional<Follow> findFollow(Long followerId, Long followeeId);
}
