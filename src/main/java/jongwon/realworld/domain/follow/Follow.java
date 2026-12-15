package jongwon.realworld.domain.follow;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jongwon.realworld.domain.AbstractEntity;
import jongwon.realworld.domain.member.Member;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.Assert;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(
    callSuper = true,
    exclude = {"follower", "followee"})
public class Follow extends AbstractEntity {

  @ManyToOne private Member follower;

  @ManyToOne private Member followee;

  public Follow(Member follower, Member followee) {
    Assert.state(!follower.equals(followee), "자기 자신을 팔로우 할 수 없습니다");

    this.follower = follower;
    this.followee = followee;
  }
}
