package jongwon.realworld.application.follow.required;

import jongwon.realworld.domain.follow.Follow;
import jongwon.realworld.domain.member.Member;
import org.springframework.data.repository.Repository;

import java.util.Optional;

public interface FollowRepository extends Repository<Follow, Long> {

  Follow save(Follow follow);

  Optional<Follow> findById(Long followId);

  Optional<Follow> findByFollowerAndFollowee(Member follower, Member followee);

  Optional<Follow> findByFollowerIdAndFolloweeId(Long followerId, Long followeeId);

  void delete(Follow follow);

  void deleteAll();
}
