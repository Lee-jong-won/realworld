package jongwon.realworld.application.follow.provided;

import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.domain.member.Member;

public interface FollowRegister {
    Follow follow(String followingUsername, String followeeUsername);
    Member unFollow(String followingUsername, String followeeUsername);
}
