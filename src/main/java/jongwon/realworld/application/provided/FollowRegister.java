package jongwon.realworld.application.provided;

import jongwon.realworld.domain.Follow;
import jongwon.realworld.domain.Member;

public interface FollowRegister {
    Follow follow(String followingEmail, String followeeEmail);
    Member unFollow(String followingEmail, String followeeEmail);
}
