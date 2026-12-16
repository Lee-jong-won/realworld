package jongwon.realworld.application.follow.provided;

import jongwon.realworld.domain.follow.Follow;

import java.util.Optional;

public interface FollowFinder {
  Optional<Follow> findFollow(String followingUsername, String followeeUsername);

  Optional<Follow> findFollow(Long followerId, Long followeeId);
}
