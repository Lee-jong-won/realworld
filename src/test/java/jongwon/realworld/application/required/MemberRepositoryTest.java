package jongwon.realworld.application.required;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
@RequiredArgsConstructor
class MemberRepositoryTest {

    final MemberRepository memberRepository;
    final EntityManager entityManager;
    
}