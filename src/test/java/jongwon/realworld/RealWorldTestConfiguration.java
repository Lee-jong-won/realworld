package jongwon.realworld;

import jongwon.realworld.domain.MemberFixture;
import jongwon.realworld.domain.PasswordEncoder;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration
public class RealWorldTestConfiguration {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return MemberFixture.createPasswordEncoder();
    }

}
