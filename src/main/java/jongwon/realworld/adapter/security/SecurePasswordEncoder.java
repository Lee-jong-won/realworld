package jongwon.realworld.adapter.security;

import jongwon.realworld.domain.member.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SecurePasswordEncoder implements PasswordEncoder {

    private final org.springframework.security.crypto.password.PasswordEncoder bCryptPasswordEncoder;

    public SecurePasswordEncoder(org.springframework.security.crypto.password.PasswordEncoder bCryptPasswordEncoder) {
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    // DIP
    // 생성자 주입을 권장하는 이유
    // 객체를 new로 생성하면 안되는 이유 (의존 주입 안티 패턴)

    @Override
    public String encode(String password) {
        return bCryptPasswordEncoder.encode(password);
    }

    @Override
    public boolean matches(String password, String passwordHash) {
        return bCryptPasswordEncoder.matches(password, passwordHash);
    }
}
