package jongwon.realworld.application.provided;

import jongwon.realworld.domain.Follow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FollowService implements FollowChecker, FollowRegister {

    @Override
    public boolean isFollowing(String loginEmail, String targetEmail) {
        return false;
    }

    @Override
    public boolean isFollowed(String loginEmail, String targetEmail) {
        return false;
    }

    @Override
    public Follow follow(String loginEmail, String targetEmail) {
        return null;
    }

    @Override
    public Follow unFollow(String loginEmail, String targetEmail) {
        return null;
    }
}
