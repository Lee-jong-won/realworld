package jongwon.realworld.domain;

import lombok.Getter;
import org.springframework.util.Assert;

import java.util.Objects;

@Getter
public class Member {

    private String username;
    private String email;
    private String passwordHash;
    private MemberStatus status;

    public Member(String username, String email, String passwordHash){
        this.username = Objects.requireNonNull(username);
        this.email = Objects.requireNonNull(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.status = MemberStatus.PENDING;
    }

    public void activate() {
        Assert.state(this.status == MemberStatus.PENDING, "PENDING 상태가 아닙니다.");
        this.status = MemberStatus.ACTIVE;
    }
}
