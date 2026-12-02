package jongwon.realworld.application.provided;

import jongwon.realworld.domain.Follow;

import java.util.Optional;

public interface FollowFinder {
    Optional<Follow> findFollow(String followingUsername, String followeeUsername);
}
