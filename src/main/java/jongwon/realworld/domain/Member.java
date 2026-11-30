package jongwon.realworld.domain;

import lombok.Getter;
import org.springframework.util.Assert;

import java.util.Objects;

@Getter
public class Member {

    private String username;
    private String email;
    private String passwordHash;
    private String image;
    private String bio;
    private MemberStatus status;

    private Member(String username, String email, String passwordHash){
        this.username = Objects.requireNonNull(username);
        this.email = Objects.requireNonNull(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);

        this.status = MemberStatus.PENDING;
    }

    public static Member register(String username, String email, String password, PasswordEncoder passwordEncoder){
        return new Member(username, email, passwordEncoder.encode(password));
    }

    public void activate() {
        Assert.state(this.status == MemberStatus.PENDING, "PENDING 상태가 아닙니다.");
        this.status = MemberStatus.ACTIVE;
    }

    public boolean verifyPassword(String password, PasswordEncoder passwordEncoder) {
        return passwordEncoder.matches(password, this.passwordHash);
    }

    public void changeUsername(String username) {
        this.username = Objects.requireNonNull(username);
    }

    public void changeEmail(String email){
        this.email = Objects.requireNonNull(email);
    }

    public void changePassword(String password, PasswordEncoder passwordEncoder) {
        this.passwordHash = passwordEncoder.encode(Objects.requireNonNull(password));
    }

    public void changeImage(String image) {
        this.image = image;
    }

    public void changeBio(String bio) {
        this.bio = bio;
    }
}
