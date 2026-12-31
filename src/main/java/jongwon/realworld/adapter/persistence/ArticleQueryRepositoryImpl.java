package jongwon.realworld.adapter.persistence;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import jongwon.realworld.application.article.provided.ArticleCursor;
import jongwon.realworld.application.article.provided.ArticleSearchCondition;
import jongwon.realworld.application.article.required.ArticlePage;
import jongwon.realworld.application.article.required.ArticleQueryRepository;
import jongwon.realworld.application.article.required.query.ArticleView;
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
  public ArticlePage findArticlePage(ArticleSearchCondition articleSearchCondition, Long viewerId) {
    QArticle article = QArticle.article;
    QMember author = new QMember("author");
    QTag filterTag = new QTag("filterTag");
    QMember favoritingMember = new QMember("favoritingMember");

    var favoritesCount = favoritesCount(article);
    var favorited = isFavorited(article, viewerId);
    var following = isFollowing(author, viewerId);

    var query =
        jpaQueryFactory
            .select(
                article.id,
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
                following)
            .from(article)
            .join(article.author, author);

    if (!isEmpty(articleSearchCondition.tagName())) {
      query.join(article.tags, filterTag);
      query.where(filterTag.name.eq(articleSearchCondition.tagName()));
    }

    if (!isEmpty(articleSearchCondition.favoritesName())) {
      query.join(article.favorites, favoritingMember);
      query.where(favoritingMember.username.eq(articleSearchCondition.favoritesName()));

      // 같은 username을 가진 여러 회원의 좋아요로 발생하는 중복 제거
      query.distinct();
    }

    if (!isEmpty(articleSearchCondition.authorName())) {
      query.where(author.username.eq(articleSearchCondition.authorName()));
    }

    List<Tuple> rows =
        query
            .where(cursorCondition(article, articleSearchCondition.cursor()))
            .orderBy(article.createdAt.desc(), article.id.desc())
            .limit((long) articleSearchCondition.limit() + 1)
            .fetch();

    return toArticlePage(
        rows,
        articleSearchCondition.limit(),
        article,
        author,
        favoritesCount,
        favorited,
        following);
  }

  @Override
  public Optional<ArticleView> findArticleViewBySlug(String slug, Long viewerId) {
    QArticle article = QArticle.article;
    QMember author = new QMember("author");
    QTag tag = new QTag("tag");

    var favoritesCount = favoritesCount(article);
    var favorited = isFavorited(article, viewerId);
    var following = isFollowing(author, viewerId);

    List<Tuple> rows =
        jpaQueryFactory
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
                tag.name)
            .from(article)
            .join(article.author, author)
            .leftJoin(article.tags, tag)
            .where(article.slug.value.eq(slug))
            .orderBy(tag.name.asc())
            .fetch();

    if (rows.isEmpty()) {
      return Optional.empty();
    }

    List<String> tags =
        rows.stream().map(row -> row.get(tag.name)).filter(Objects::nonNull).distinct().toList();

    Tuple first = rows.getFirst();

    return Optional.of(
        toArticleView(
            first,
            article,
            author,
            tags,
            favoritesCount,
            favorited,
            Boolean.TRUE.equals(first.get(following))));
  }

  @Override
  public ArticlePage findFolloweeArticlePage(Member follower, ArticleCursor cursor, int limit) {
    QArticle article = QArticle.article;
    QMember author = new QMember("author");
    Long viewerId = follower.getId();

    var favoritesCount = favoritesCount(article);
    var favorited = isFavorited(article, viewerId);
    var followsAuthor = isFollowing(author, viewerId);

    // 태그 조인 없이 게시글 단위로 페이징
    List<Tuple> rows =
        jpaQueryFactory
            .select(
                article.id,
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
                favorited)
            .from(article)
            .join(article.author, author)
            .where(followsAuthor, cursorCondition(article, cursor))
            .orderBy(article.createdAt.desc(), article.id.desc())
            .limit((long) limit + 1)
            .fetch();

    return toArticlePage(rows, limit, article, author, favoritesCount, favorited, followsAuthor);
  }

  private boolean isEmpty(String condition) {
    return condition == null || condition.isBlank();
  }

  private Expression<Long> favoritesCount(QArticle article) {
    QArticle favoriteArticle = new QArticle("favoriteArticle");
    QMember favoriteMember = new QMember("favoriteMember");

    return JPAExpressions.select(favoriteMember.id.count())
        .from(favoriteArticle)
        .join(favoriteArticle.favorites, favoriteMember)
        .where(favoriteArticle.id.eq(article.id));
  }

  private BooleanExpression isFavorited(QArticle article, Long viewerId) {
    QArticle favoriteArticle = new QArticle("favoriteArticle");
    QMember favoriteMember = new QMember("favoriteMember");

    return JPAExpressions.selectOne()
        .from(favoriteArticle)
        .join(favoriteArticle.favorites, favoriteMember)
        .where(favoriteArticle.id.eq(article.id), favoriteMember.id.eq(viewerId))
        .exists();
  }

  private BooleanExpression isFollowing(QMember author, Long viewerId) {
    QFollow follow = new QFollow("viewerFollow");

    return JPAExpressions.selectOne()
        .from(follow)
        .where(follow.follower.id.eq(viewerId), follow.followee.id.eq(author.id))
        .exists();
  }

  private Map<Long, List<String>> findTagsByArticleIds(List<Long> articleIds) {
    if (articleIds.isEmpty()) {
      return Map.of();
    }

    QArticle article = QArticle.article;
    QTag tag = new QTag("resultTag");

    List<Tuple> tagRows =
        jpaQueryFactory
            .select(article.id, tag.name)
            .from(article)
            .join(article.tags, tag)
            .where(article.id.in(articleIds))
            .orderBy(tag.name.asc())
            .fetch();

    return tagRows.stream()
        .collect(
            Collectors.groupingBy(
                row -> row.get(article.id),
                Collectors.mapping(row -> row.get(tag.name), Collectors.toList())));
  }

  private ArticleView toArticleView(
      Tuple row,
      QArticle article,
      QMember author,
      List<String> tags,
      Expression<Long> favoritesCount,
      Expression<Boolean> favorited,
      boolean following) {

    return new ArticleView(
        row.get(article.slug.value),
        row.get(article.title),
        row.get(article.description),
        row.get(article.body),
        tags,
        row.get(article.createdAt),
        row.get(article.modifiedAt),
        Boolean.TRUE.equals(row.get(favorited)),
        Objects.requireNonNull(row.get(favoritesCount)),
        row.get(author.username),
        row.get(author.bio),
        row.get(author.image.url),
        following);
  }

  private BooleanExpression cursorCondition(QArticle article, ArticleCursor cursor) {
    if (cursor == null) {
      return null;
    }

    return article
        .createdAt
        .lt(cursor.createdAt())
        .or(article.createdAt.eq(cursor.createdAt()).and(article.id.lt(cursor.id())));
  }

  private ArticlePage toArticlePage(
      List<Tuple> rows,
      int limit,
      QArticle article,
      QMember author,
      Expression<Long> favoritesCount,
      Expression<Boolean> favorited,
      Expression<Boolean> following) {
    if (rows.isEmpty()) {
      return new ArticlePage(List.of(), false, null);
    }

    boolean hasNext = rows.size() > limit;
    List<Tuple> pageRows = hasNext ? rows.subList(0, limit) : rows;

    List<Long> articleIds = pageRows.stream().map(row -> row.get(article.id)).toList();

    Map<Long, List<String>> tagsByArticleId = findTagsByArticleIds(articleIds);

    List<ArticleView> articles =
        pageRows.stream()
            .map(
                row ->
                    toArticleView(
                        row,
                        article,
                        author,
                        tagsByArticleId.getOrDefault(row.get(article.id), List.of()),
                        favoritesCount,
                        favorited,
                        Boolean.TRUE.equals(row.get(following))))
            .toList();

    ArticleCursor nextCursor = null;

    if (hasNext) {
      Tuple last = pageRows.getLast();

      nextCursor = new ArticleCursor(last.get(article.createdAt), last.get(article.id));
    }

    return new ArticlePage(articles, hasNext, nextCursor);
  }
}
