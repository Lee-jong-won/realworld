package jongwon.realworld.domain.member;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jongwon.realworld.domain.AbstractEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.NaturalId;

import java.util.Objects;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(callSuper = true)
public class Member extends AbstractEntity {

    @Embedded
    @NaturalId
    private Email email;

    private String passwordHash;

    private String username;

    @Embedded
    private Image image;

    private String bio;

        public static Member register(MemberRegisterRequest createRequest, PasswordEncoder passwordEncoder){
        Member member = new Member();

        member.username = Objects.requireNonNull(createRequest.username());
        member.email = new Email(Objects.requireNonNull(createRequest.email()));
        member.passwordHash = Objects.requireNonNull(passwordEncoder.encode(createRequest.password()));

        return member;
    }

    public boolean verifyPassword(String password, PasswordEncoder passwordEncoder) {
        return passwordEncoder.matches(password, this.passwordHash);
    }

    public void updateInfo(MemberInfoUpdateRequest memberInfoUpdateRequest, PasswordEncoder passwordEncoder){
        if(memberInfoUpdateRequest.email() != null)
            changeEmail(memberInfoUpdateRequest.email());
        if(memberInfoUpdateRequest.image() != null)
            changeImage(memberInfoUpdateRequest.image());
        if(memberInfoUpdateRequest.bio() != null)
            changeBio(memberInfoUpdateRequest.bio());
        if(memberInfoUpdateRequest.password() != null)
            changePassword(memberInfoUpdateRequest.password(), passwordEncoder);
        if(memberInfoUpdateRequest.username() != null)
            changeUsername(memberInfoUpdateRequest.username());
    }

    public void changeUsername(String username) {
        this.username = Objects.requireNonNull(username);
    }

    public void changeEmail(String email){
        this.email = new Email(Objects.requireNonNull(email));
    }

    public void changePassword(String password, PasswordEncoder passwordEncoder) {
        this.passwordHash = passwordEncoder.encode(Objects.requireNonNull(password));
    }

    public void changeImage(String image){
            this.image = new Image(Objects.requireNonNull(image));
    }

    public void changeBio(String bio){
            this.bio = Objects.requireNonNull(bio);
    }
}
