package jongwon.realworld.adapter.persistence;

import com.querydsl.jpa.impl.JPAQueryFactory;
import jongwon.realworld.application.member.required.MemberQueryRepository;
import jongwon.realworld.application.member.required.query.MemberView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@RequiredArgsConstructor
@Repository
public class MemberQueryRepositoryImpl implements MemberQueryRepository {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Optional<MemberView> findByUsername(String username) {
        return Optional.empty();
    }
}
