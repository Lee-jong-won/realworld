package jongwon.realworld.domain.member;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import java.util.Objects;
import jongwon.realworld.domain.AbstractEntity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.NaturalId;

import static java.util.Objects.requireNonNull;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(callSuper = true)
public class Member extends AbstractEntity {

  @Embedded @NaturalId private Email email;

  private String passwordHash;

  private String username;

  @Embedded private Image image;

  private String bio;

  public static Member register(
      MemberRegisterRequest createRequest, PasswordEncoder passwordEncoder) {
    Member member = new Member();

    member.username = requireNonNull(createRequest.username());
    member.email = new Email(requireNonNull(createRequest.email()));
    member.passwordHash = requireNonNull(passwordEncoder.encode(createRequest.password()));

    return member;
  }

  public boolean verifyPassword(String password, PasswordEncoder passwordEncoder) {
    return passwordEncoder.matches(password, this.passwordHash);
  }

  public void updateInfo(
      MemberInfoUpdateRequest memberInfoUpdateRequest, PasswordEncoder passwordEncoder) {
    this.email = new Email(requireNonNull(memberInfoUpdateRequest.email()));
    this.passwordHash = passwordEncoder.encode(requireNonNull(memberInfoUpdateRequest.password()));
    this.username = requireNonNull(memberInfoUpdateRequest.username());
    this.image = memberInfoUpdateRequest.image() == null ? null : new Image(memberInfoUpdateRequest.image());
    this.bio = memberInfoUpdateRequest.bio() == null ? null : memberInfoUpdateRequest.bio();
  }
}
