package jongwon.realworld.adapter.persistence;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jongwon.realworld.application.comment.required.CommentQueryRepository;
import jongwon.realworld.application.comment.required.query.CommentView;
import jongwon.realworld.domain.comment.QComment;
import jongwon.realworld.domain.follow.QFollow;
import jongwon.realworld.domain.member.QMember;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CommentQueryRepositoryImpl implements CommentQueryRepository {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Optional<CommentView> findCommentViewById(Long id, Long viewerId) {
        QComment comment = QComment.comment;
        QMember member = QMember.member;
        QFollow follow = new QFollow("viewerFollow");

        BooleanExpression following = JPAExpressions
                .selectOne()
                .from(follow)
                .where(
                        follow.follower.id.eq(viewerId),
                        follow.followee.id.eq(member.id)
                )
                .exists();

        CommentView result = jpaQueryFactory
                .select(Projections.constructor(
                        CommentView.class,
                        comment.id,
                        comment.createdAt,
                        comment.modifiedAt,
                        comment.body,
                        member.username,
                        member.bio,
                        member.image.url,
                        following
                ))
                .from(comment)
                .join(comment.author, member)
                .where(comment.id.eq(id))
                .fetchOne();

        return Optional.ofNullable(result);
    }

    @Override
    public List<CommentView> findCommentViewsByArticle(Long articleId, Long viewerId) {
        QComment comment = QComment.comment;
        QMember member = QMember.member;
        QFollow follow = new QFollow("viewerFollow");

        BooleanExpression following = JPAExpressions
                .selectOne()
                .from(follow)
                .where(
                        follow.follower.id.eq(viewerId),
                        follow.followee.id.eq(member.id)
                )
                .exists();

        return jpaQueryFactory
                .select(Projections.constructor(
                        CommentView.class,
                        comment.id,
                        comment.createdAt,
                        comment.modifiedAt,
                        comment.body,
                        member.username,
                        member.bio,
                        member.image.url,
                        following
                ))
                .from(comment)
                .join(comment.author, member)
                .where(comment.article.id.eq(articleId))
                .orderBy(comment.createdAt.asc())
                .fetch();
    }
}
