package jongwon.realworld.application.provided.follow;

import jongwon.realworld.domain.follow.Follow;

import java.util.Optional;

public interface FollowFinder {
    Optional<Follow> findFollow(String followingUsername, String followeeUsername);
}
