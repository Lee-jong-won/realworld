package jongwon.realworld.adapter.persistence;


import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jongwon.realworld.application.article.required.ArticleQueryRepository;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.QArticle;
import jongwon.realworld.domain.follow.QFollow;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.QMember;
import jongwon.realworld.domain.tag.QTag;
import lombok.RequiredArgsConstructor;
import org.eclipse.jdt.internal.compiler.problem.AbortCompilationUnit;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ArticleQueryRepositoryImpl implements ArticleQueryRepository {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<Article> findFolloweeArticles(Member follower, int offset, int limit) {
        QFollow qFollow = QFollow.follow;
        QArticle qArticle = QArticle.article;

        return jpaQueryFactory
                .select(qArticle)
                .from(qFollow)
                .innerJoin(qArticle).on(qArticle.author.eq(qFollow.followee))
                .where(qFollow.follower.eq(follower))
                .offset(offset)
                .limit(limit)
                .orderBy(qArticle.createdAt.desc())
                .stream().toList();
    }

    @Override
    public List<Article> findArticles(String tagName,
                                      String authorName,
                                      String favoritesName,
                                      int offset,
                                      int limit) {
        QMember qMember = QMember.member;
        QArticle qArticle = QArticle.article;
        QTag qTag = QTag.tag;

        return jpaQueryFactory
                .selectDistinct(qArticle)
                .from(qArticle)
                .leftJoin(qArticle.tags, qTag)
                .leftJoin(qArticle.favorites, qMember)
                .where(tagNameEq(tagName), favoritesNameEq(favoritesName), authorNameEq(authorName))
                .offset(offset)
                .limit(limit)
                .orderBy(qArticle.createdAt.desc())
                .stream().toList();
    }

    private BooleanExpression tagNameEq(String tagName){
        if(isEmpty(tagName))
            return null;
        return QTag.tag.name.eq(tagName);
    }

    private BooleanExpression favoritesNameEq(String favoriteName){
        if(isEmpty(favoriteName))
            return null;
        return QMember.member.username.eq(favoriteName);
    }

    private BooleanExpression authorNameEq(String authorName){
        if(isEmpty(authorName))
            return null;
        return QArticle.article.author.username.eq(authorName);
    }

    private boolean isEmpty(String condition){
        return condition == null || condition.isBlank();
    }

}
