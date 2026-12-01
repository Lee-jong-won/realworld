package jongwon.realworld.application.required;

import jongwon.realworld.domain.Follow;
import jongwon.realworld.domain.Member;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface FollowRepository extends Repository<Follow, Long> {

    Follow save(Follow follow);
    Optional<Follow> findById(Long followId);
    Optional<Follow> findByFollowerAndFollowee(Member follower, Member followee);
    void removeById(Long id);
}
