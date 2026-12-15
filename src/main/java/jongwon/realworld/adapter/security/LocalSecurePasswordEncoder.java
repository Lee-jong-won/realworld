package jongwon.realworld.adapter.security;

import jongwon.realworld.domain.member.PasswordEncoder;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("local")
public class LocalSecurePasswordEncoder implements PasswordEncoder {
    @Override
    public String encode(String password) {
        return password;
    }

    @Override
    public boolean matches(String password, String passwordHash) {
        return password.equals(passwordHash);
    }
}
