package jongwon.realworld.adapter.persistence;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import jongwon.realworld.application.article.required.ArticleQueryRepository;
import jongwon.realworld.application.article.required.query.ArticleView;
import jongwon.realworld.domain.article.Article;
import jongwon.realworld.domain.article.QArticle;
import jongwon.realworld.domain.follow.QFollow;
import jongwon.realworld.domain.member.Member;
import jongwon.realworld.domain.member.QMember;
import jongwon.realworld.domain.tag.QTag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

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
        .innerJoin(qArticle)
        .on(qArticle.author.eq(qFollow.followee))
        .where(qFollow.follower.eq(follower))
        .offset(offset)
        .limit(limit)
        .orderBy(qArticle.createdAt.desc())
        .stream()
        .toList();
  }

  @Override
  public List<Article> findArticles(
      String tagName, String authorName, String favoritesName, int offset, int limit) {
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
        .stream()
        .toList();
  }

  @Override
  public Optional<ArticleView> findArticleViewBySlug(String slug, Long viewerId) {
    QArticle article = QArticle.article;
    QMember author = new QMember("author");
    QTag tag = new QTag("tag");

    QArticle favoriteArticle = new QArticle("favoriteArticle");
    QMember favoriteMember = new QMember("favoriteMember");
    QFollow follow = new QFollow("viewerFollow");

    var favoritesCount = JPAExpressions
            .select(favoriteMember.id.count())
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(favoriteArticle.id.eq(article.id));

    var favorited = JPAExpressions
            .selectOne()
            .from(favoriteArticle)
            .join(favoriteArticle.favorites, favoriteMember)
            .where(
                    favoriteArticle.id.eq(article.id),
                    favoriteMember.id.eq(viewerId)
            )
            .exists();

    var following = JPAExpressions
            .selectOne()
            .from(follow)
            .where(
                    follow.follower.id.eq(viewerId),
                    follow.followee.id.eq(author.id)
            )
            .exists();

    List<Tuple> rows = jpaQueryFactory
            .select(
                    article.slug.value,
                    article.title,
                    article.description,
                    article.body,
                    article.createdAt,
                    article.modifiedAt,
                    author.username,
                    author.bio,
                    author.image.url,
                    favoritesCount,
                    favorited,
                    following,
                    tag.name
            )
            .from(article)
            .join(article.author, author)
            .leftJoin(article.tags, tag)
            .where(article.slug.value.eq(slug))
            .orderBy(tag.name.asc())
            .fetch();

    if (rows.isEmpty()) {
      return Optional.empty();
    }

    List<String> tags = rows.stream()
            .map(row -> row.get(tag.name))
            .filter(Objects::nonNull)
            .distinct()
            .toList();

    Tuple first = rows.getFirst();

    return Optional.of(new ArticleView(
            first.get(article.slug.value),
            first.get(article.title),
            first.get(article.description),
            first.get(article.body),
            tags,
            first.get(article.createdAt),
            first.get(article.modifiedAt),
            first.get(favorited),
            first.get(favoritesCount),
            first.get(author.username),
            first.get(author.bio),
            first.get(author.image.url),
            first.get(following)
    ));
  }

  private BooleanExpression tagNameEq(String tagName) {
    if (isEmpty(tagName)) return null;
    return QTag.tag.name.eq(tagName);
  }

  private BooleanExpression favoritesNameEq(String favoriteName) {
    if (isEmpty(favoriteName)) return null;
    return QMember.member.username.eq(favoriteName);
  }

  private BooleanExpression authorNameEq(String authorName) {
    if (isEmpty(authorName)) return null;
    return QArticle.article.author.username.eq(authorName);
  }

  private boolean isEmpty(String condition) {
    return condition == null || condition.isBlank();
  }
}
