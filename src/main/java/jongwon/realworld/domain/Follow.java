package jongwon.realworld.domain;


import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.util.Assert;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(callSuper = true)
public class Follow extends AbstractEntity {

    @ManyToOne
    private Member follower;

    @ManyToOne
    private Member followee;

    public static Follow follow(Member follower, Member followee){
        Assert.state(!follower.equals(followee), "자기 자신을 팔로우 할 수 없습니다");

        Follow follow = new Follow();
        follow.follower = follower;
        follow.followee = followee;

        return follow;
    }
}
