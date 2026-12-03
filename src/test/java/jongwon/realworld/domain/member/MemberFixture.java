package jongwon.realworld.domain.member;

import jakarta.annotation.Nonnull;
import org.jspecify.annotations.NonNull;

public class MemberFixture {

    public static @Nonnull MemberRegisterRequest createMemberRegisterRequest(String email) {
        return createMemberRegisterRequest("jongwon", email);
    }

    public static @NonNull MemberRegisterRequest createMemberRegisterRequest() {
        return createMemberRegisterRequest("jongwon@realworld.app");
    }

    public static @NonNull MemberRegisterRequest createMemberRegisterRequest(String username, String email){
        return new MemberRegisterRequest(username, email, "hwapyeong");
    }

    public static @NonNull Member createMember(){
        return Member.register(createMemberRegisterRequest(), createPasswordEncoder());
    }

    public static @NonNull Member createMember(String email){
        return Member.register(createMemberRegisterRequest(email), createPasswordEncoder());
    }


    public static @NonNull PasswordEncoder createPasswordEncoder() {
        return new PasswordEncoder() {
            @Override
            public String encode(String password) {
                return password.toUpperCase();
            }

            @Override
            public boolean matches(String password, String passwordHash) {
                return encode(password).equals(passwordHash);
            }
        };
    }
}
