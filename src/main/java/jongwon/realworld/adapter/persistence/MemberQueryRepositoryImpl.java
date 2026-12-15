package jongwon.realworld.adapter.persistence;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jongwon.realworld.application.member.required.MemberQueryRepository;
import jongwon.realworld.application.member.required.query.MemberView;
import jongwon.realworld.domain.follow.QFollow;
import jongwon.realworld.domain.member.QMember;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Repository
public class MemberQueryRepositoryImpl implements MemberQueryRepository {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Optional<MemberView> findMemberViewByUsername(String username, Long viewerId) {
        QMember member = new QMember("member");
        QFollow follow = new QFollow("viewerFollow");

        var following = JPAExpressions
                .selectOne()
                .from(follow)
                .where(
                        follow.follower.id.eq(viewerId),
                        follow.followee.id.eq(member.id)
                )
                .exists();

        List<Tuple> rows = jpaQueryFactory
                .select(
                      member.username,
                      member.bio,
                      member.image.url,
                      following
                )
                .from(member)
                .where(member.username.eq(username))
                .fetch();

        if(rows.isEmpty())
            return Optional.empty();

        Tuple first = rows.getFirst();

        return Optional.of(new MemberView(
                first.get(member.username),
                first.get(member.bio),
                first.get(member.image.url),
                first.get(following)
        ));
    }
}
