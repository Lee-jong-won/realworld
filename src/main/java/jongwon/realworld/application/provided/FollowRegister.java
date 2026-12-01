package jongwon.realworld.application.provided;

import jongwon.realworld.domain.Follow;

public interface FollowRegister {
    Follow follow(String loginEmail, String targetEmail);
    void unFollow(String loginEmail, String targetEmail);
}
