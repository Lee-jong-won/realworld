package jongwon.realworld.application.provided;

public interface FollowChecker {
    boolean isFollowing(String loginEmail, String targetEmail);
    boolean isFollowed(String loginEmail, String targetEmail);
}
